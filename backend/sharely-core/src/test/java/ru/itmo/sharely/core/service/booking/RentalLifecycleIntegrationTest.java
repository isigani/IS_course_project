package ru.itmo.sharely.core.service.booking;

import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;
import ru.itmo.sharely.core.RentalFlowTest;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RentalLifecycleIntegrationTest extends RentalFlowTest {

    private static final String CLIENT = "ilya.novikov@gmail.com";
    private static final long CLIENT_ID = 3;
    private static final String UNVERIFIED_CLIENT = "alina.v@yandex.ru";
    private static final String EMPLOYEE_POINT_2 = "ivanov@sharely.ru";
    private static final String EMPLOYEE_POINT_3 = "sidorov@sharely.ru";
    private static final String TECHNICIAN = "volkov@sharely.ru";
    private static final String TECHNICIAN_POINT_3 = "orlova@sharely.ru";

    @BeforeEach
    @AfterEach
    void resetClient() {
        resetClients();
    }

    @Test
    void paidExtensionMovesEndDateAndAddsRent() throws Exception {
        long rentalId = issued(1, 1, EMPLOYEE_POINT_2);
        String client = login(CLIENT, SEED_PASSWORD);
        Map<String, Object> to3 = Map.of("newEndDate", today.plusDays(3));

        perform(post("/api/bookings/" + rentalId + "/extension/quote"), client, to3)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.extraDays").value(2))
                .andExpect(jsonPath("$.amount").value(900.00));
        perform(post("/api/bookings/" + rentalId + "/extension"), client, Map.of("newEndDate", today.plusDays(20)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("14 суток")));
        perform(post("/api/bookings/" + rentalId + "/extension"), client, to3)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.applied").value(false));
        perform(post("/api/bookings/" + rentalId + "/extension"), client, Map.of("newEndDate", today.plusDays(4)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("ожидает оплаты")));

        Map<String, Object> event = outbox("PAYMENT", "CREATE_PAYMENT", rentalId);
        assertThat(event).containsEntry("type", "EXTENSION").containsEntry("end_date", today.plusDays(3).toString());
        paySpecific(rentalId, "EXTENSION", new BigDecimal("900.00"), lastPaymentEventId(rentalId));

        assertThat(automation.applyPaidExtensions()).isEqualTo(1);
        assertThat(automation.applyPaidExtensions()).isZero();
        assertThat(jdbc.queryForMap("SELECT end_date, rent_amount FROM sharely_core.rental WHERE id = ?", rentalId))
                .containsEntry("end_date", Date.valueOf(today.plusDays(3)))
                .containsEntry("rent_amount", new BigDecimal("2040.00"));
    }

    @Test
    void extensionPaidAfterReturnIsRefunded() throws Exception {
        long rentalId = issued(2, 2, EMPLOYEE_POINT_2);
        String client = login(CLIENT, SEED_PASSWORD);
        perform(post("/api/bookings/" + rentalId + "/extension"), client, Map.of("newEndDate", today.plusDays(2)))
                .andExpect(status().isOk());
        long eventId = lastPaymentEventId(rentalId);
        perform(post("/api/operations/rentals/" + rentalId + "/return"), login(EMPLOYEE_POINT_2, SEED_PASSWORD),
                Map.of("completeness", "Пароочиститель")).andExpect(status().isOk());

        paySpecific(rentalId, "EXTENSION", new BigDecimal("300.00"), eventId);
        assertThat(automation.applyPaidExtensions()).isZero();
        assertThat(automation.applyPaidExtensions()).isZero();

        Map<String, Object> refund = outbox("PAYMENT", "REFUND_PAYMENT", rentalId);
        assertThat(refund).containsEntry("of_type", "EXTENSION").containsEntry("amount", "300.00");
        assertThat(outboxCount("PAYMENT", "REFUND_PAYMENT", rentalId)).isEqualTo(1);
    }

    @Test
    void buyoutCountsRentAndDepositAndSellsUnitAfterPayment() throws Exception {
        long rentalId = issued(7, 1, EMPLOYEE_POINT_2);
        String client = login(CLIENT, SEED_PASSWORD);

        perform(get("/api/bookings/" + rentalId + "/buyout"), client, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(45000.00))
                .andExpect(jsonPath("$.rentCredit").value(1710.00))
                .andExpect(jsonPath("$.depositCredit").value(21000.00))
                .andExpect(jsonPath("$.toPay").value(22290.00));
        perform(post("/api/bookings/" + rentalId + "/buyout"), client, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
        perform(post("/api/bookings/" + rentalId + "/buyout"), client, null).andExpect(status().isConflict());
        assertThat(outbox("PAYMENT", "CREATE_PAYMENT", rentalId))
                .containsEntry("type", "BUYOUT").containsEntry("amount", "22290.00");
        perform(post("/api/operations/rentals/" + rentalId + "/return"), login(EMPLOYEE_POINT_2, SEED_PASSWORD),
                Map.of("completeness", "Приставка")).andExpect(status().isConflict());

        paySpecific(rentalId, "BUYOUT", new BigDecimal("22290.00"), lastPaymentEventId(rentalId));
        assertThat(automation.completePaidBuyouts()).isEqualTo(1);

        assertThat(rentalStatus(rentalId)).isEqualTo("CLOSED");
        assertThat(unitStatus(rentalId)).isEqualTo("SOLD");
        assertThat(jdbc.queryForObject("SELECT status FROM sharely_core.buyout WHERE rental_id = ?", String.class,
                rentalId)).isEqualTo("PAID");
        assertThat(outbox("RATING", "RATING_CHANGE", rentalId)).containsEntry("event_type", "BUYOUT");
        assertThat(outboxCount("PAYMENT", "REFUND_PAYMENT", rentalId)).isZero();
    }

    @Test
    void cheapBuyoutCompletesAtOnceAndReturnsDifference() throws Exception {
        jdbc.update("UPDATE sharely_core.equipment_unit SET buyout_price = 20000 WHERE id = 18");
        try {
            long rentalId = issued(8, 2, EMPLOYEE_POINT_2);
            String client = login(CLIENT, SEED_PASSWORD);
            perform(post("/api/bookings/" + rentalId + "/buyout"), client, null)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("PAID"))
                    .andExpect(jsonPath("$.quote.toRefund").value(6400.00));
            assertThat(outbox("PAYMENT", "REFUND_PAYMENT", rentalId))
                    .containsEntry("of_type", "RENT").containsEntry("amount", "6400.00");

            long other = issued(3, 2, EMPLOYEE_POINT_2);
            perform(get("/api/bookings/" + other + "/buyout"), client, null)
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.detail").value(containsString("не предусмотрен")));
        } finally {
            jdbc.update("UPDATE sharely_core.equipment_unit SET buyout_price = 48000 WHERE id = 18");
        }
    }

    @Test
    void quoteMatchesBusinessExample() throws Exception {
        perform(post("/api/bookings/quote"), login(CLIENT, SEED_PASSWORD), request(1, 1, 10, 13))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days").value(4))
                .andExpect(jsonPath("$.discountPercent").value(15))
                .andExpect(jsonPath("$.rentAmount").value(2040.00))
                .andExpect(jsonPath("$.depositAmount").value(5600.00))
                .andExpect(jsonPath("$.deliveryCost").value(0))
                .andExpect(jsonPath("$.total").value(7640.00));
    }

    @Test
    void bookingHoldsUnitRequestsPaymentAndAllowsOnlyOneUnpaid() throws Exception {
        String client = login(CLIENT, SEED_PASSWORD);
        JsonNode created = body(perform(post("/api/bookings"), client, request(3, 1, 20, 21))
                .andExpect(status().isCreated()));
        long rentalId = created.at("/booking/id").asLong();
        assertThat(created.at("/booking/status").asText()).isEqualTo("AWAITING_PAYMENT");
        assertThat(created.at("/booking/pickupCode").asText()).matches("[0-9]{6}");

        Map<String, Object> payment = outbox("PAYMENT", "CREATE_PAYMENT", rentalId);
        assertThat(new BigDecimal((String) payment.get("amount")))
                .isEqualByComparingTo(created.at("/quote/total").decimalValue());

        perform(post("/api/bookings"), client, request(3, 2, 25, 26))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("неоплаченная")));
        perform(get("/api/bookings"), client, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(rentalId));
        perform(get("/api/bookings/" + rentalId), login("artem.k@mail.ru", SEED_PASSWORD), null)
                .andExpect(status().isNotFound());
    }

    @Test
    void endingRentalIsRemindedOnceAndReturnedByCourier() throws Exception {
        long rentalId = issued(1, 1, EMPLOYEE_POINT_2);
        assertThat(automation.remindEnding()).isPositive();
        automation.remindEnding();
        assertThat(outboxCount("NOTIFY", "RENTAL_ENDING", rentalId)).isEqualTo(2);
        assertThat(outbox("NOTIFY", "RENTAL_ENDING", rentalId)).containsEntry("end_date", today.plusDays(1).toString());

        String client = login(CLIENT, SEED_PASSWORD);
        String courier = "/api/bookings/" + rentalId + "/courier-return";
        perform(post(courier), client, Map.of("address", " ")).andExpect(status().isBadRequest());
        perform(post(courier), client, Map.of("address", "Санкт-Петербург, Кронверкский пр., 49"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.notifiedStaff").value(1));
        perform(post(courier), client, Map.of("address", "Другой адрес")).andExpect(status().isConflict());
        assertThat(outbox("NOTIFY", "COURIER_RETURN", rentalId))
                .containsEntry("user_id", "3")
                .containsEntry("address", "Санкт-Петербург, Кронверкский пр., 49");
        assertThat(outboxCount("NOTIFY", "COURIER_RETURN_ACCEPTED", rentalId)).isEqualTo(2);

        perform(post("/api/operations/rentals/" + rentalId + "/return"), login(EMPLOYEE_POINT_2, SEED_PASSWORD),
                Map.of("completeness", "Перфоратор, кейс")).andExpect(status().isOk());
        perform(post(courier), client, Map.of("address", "Адрес")).andExpect(status().isConflict());
    }

    @Test
    void successfulPaymentConfirmsBookingAndNotifiesClient() throws Exception {
        long rentalId = book(10, 3, 30, 31);
        pay(rentalId);

        assertThat(rentalStatus(rentalId)).isEqualTo("CONFIRMED");
        assertThat(outboxCount("NOTIFY", "BOOKING_CONFIRMED", rentalId)).isEqualTo(2);
        assertThat(jdbc.queryForObject("""
                SELECT COUNT(*) FROM sharely_core.outbox_event
                WHERE event_type = 'BOOKING_CONFIRMED' AND payload ->> 'body' LIKE ?""", Long.class,
                "%№" + rentalId + "%")).isEqualTo(2);
    }

    @Test
    void earlyCancelRefundsEverythingLateCancelHoldsOneDay() throws Exception {
        String client = login(CLIENT, SEED_PASSWORD);
        long early = book(10, 3, 40, 41);
        BigDecimal paid = pay(early);
        perform(post("/api/bookings/" + early + "/cancel"), client, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lateCancel").value(false))
                .andExpect(jsonPath("$.refund").value(paid.doubleValue()));
        assertThat(outbox("PAYMENT", "REFUND_PAYMENT", early).get("amount")).isEqualTo(paid.toPlainString());
        assertThat(outboxCount("RATING", "RATING_CHANGE", early)).isZero();

        long late = book(1, 3, 0, 1);
        BigDecimal latePaid = pay(late);
        BigDecimal dayCost = jdbc.queryForObject(
                "SELECT ROUND(rent_amount / 2, 2) FROM sharely_core.rental WHERE id = ?", BigDecimal.class, late);
        perform(post("/api/bookings/" + late + "/cancel"), client, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.lateCancel").value(true))
                .andExpect(jsonPath("$.refund").value(latePaid.subtract(dayCost).doubleValue()));
        assertThat(outbox("RATING", "RATING_CHANGE", late)).containsEntry("event_type", "LATE_CANCEL");
    }

    @Test
    void unpaidCancelStartsPauseAndLatePaymentIsReturned() throws Exception {
        String client = login(CLIENT, SEED_PASSWORD);
        long rentalId = book(3, 1, 50, 51);
        perform(post("/api/bookings/" + rentalId + "/cancel"), client, null).andExpect(status().isOk());
        perform(post("/api/bookings"), client, request(3, 1, 55, 56))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("после")));

        insertPayment(rentalId, new BigDecimal("1000.00"));
        assertThat(automation.refundCancelledPayments()).isEqualTo(1);
        assertThat(automation.refundCancelledPayments()).isZero();
        assertThat(outbox("PAYMENT", "REFUND_PAYMENT", rentalId).get("amount")).isEqualTo("1000.00");
    }

    @Test
    void unpaidBookingExpiresThroughStoredProcedure() throws Exception {
        long rentalId = book(3, 1, 60, 61);
        jdbc.update("UPDATE sharely_core.rental SET expires_at = NOW() - INTERVAL '1 minute' WHERE id = ?", rentalId);

        automation.expireUnpaid();

        assertThat(rentalStatus(rentalId)).isEqualTo("CANCELLED");
        assertThat(jdbc.queryForObject("""
                SELECT booking_blocked_until > NOW() FROM sharely_core.client_profile WHERE id = ?""",
                Boolean.class, CLIENT_ID)).isTrue();
    }

    @Test
    void trustLevelAndVerificationLimitsAreEnforced() throws Exception {
        String client = login(CLIENT, SEED_PASSWORD);
        jdbc.update("UPDATE sharely_core.client_profile SET rating = 20 WHERE id = ?", CLIENT_ID);
        perform(post("/api/bookings/quote"), client, request(4, 2, 10, 11))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("класса B")));
        perform(post("/api/bookings/quote"), client, request(1, 1, 10, 14))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("3 суток")));

        jdbc.update("UPDATE sharely_core.client_profile SET rating = 5 WHERE id = ?", CLIENT_ID);
        perform(post("/api/bookings/quote"), client, request(1, 1, 10, 11))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("заблокирована")));

        jdbc.update("UPDATE sharely_core.client_profile SET rating = 70, debt = 500 WHERE id = ?", CLIENT_ID);
        perform(post("/api/bookings/quote"), client, request(1, 1, 10, 11))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("задолженности")));

        String unverified = login(UNVERIFIED_CLIENT, SEED_PASSWORD);
        perform(post("/api/bookings/quote"), unverified, request(7, 1, 10, 11))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("очной проверки")));
        Map<String, Object> courier = Map.of("modelId", 1, "pointId", 1, "startDate", today.plusDays(10),
                "endDate", today.plusDays(11), "deliveryType", "COURIER", "deliveryAddress", "Невский, 1");
        perform(post("/api/bookings/quote"), unverified, courier)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value(containsString("самовывоз")));
        perform(post("/api/bookings/quote"), login(EMPLOYEE_POINT_2, SEED_PASSWORD), request(1, 1, 10, 11))
                .andExpect(status().isForbidden());
    }

    @Test
    void fullRentalWithOverdueAndDamagesSettlesDeposit() throws Exception {
        long rentalId = book(3, 2, 0, 1);
        pay(rentalId);
        String code = jdbc.queryForObject("SELECT pickup_code FROM sharely_core.rental WHERE id = ?", String.class,
                rentalId);
        String employee = login(EMPLOYEE_POINT_2, SEED_PASSWORD);

        issue(rentalId, login(EMPLOYEE_POINT_3, SEED_PASSWORD), code).andExpect(status().isForbidden());
        issue(rentalId, employee, code.equals("000000") ? "111111" : "000000").andExpect(status().isBadRequest());
        perform(get("/api/operations/rentals/by-code/" + code), employee, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + rentalId + ")]").exists());
        issue(rentalId, employee, code)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rental.status").value("ACTIVE"));
        assertThat(unitStatus(rentalId)).isEqualTo("RENTED");

        jdbc.update("UPDATE sharely_core.rental SET start_date = ?, end_date = ? WHERE id = ?",
                today.minusDays(4), today.minusDays(2), rentalId);
        assertThat(automation.markOverdue()).isGreaterThanOrEqualTo(1);
        assertThat(rentalStatus(rentalId)).isEqualTo("OVERDUE");

        perform(post("/api/operations/rentals/" + rentalId + "/return"), employee,
                Map.of("completeness", "Перфоратор, кейс", "photoUrls", List.of("/uploads/r1.jpg")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overdueDays").value(2))
                .andExpect(jsonPath("$.penalty").value(1200.00));
        assertThat(rentalStatus(rentalId)).isEqualTo("INSPECTION");

        String technician = login(TECHNICIAN, SEED_PASSWORD);
        perform(post("/api/operations/rentals/" + rentalId + "/inspection"), employee, null)
                .andExpect(status().isForbidden());
        perform(get("/api/operations/inspections/queue"), technician, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + rentalId + ")]").exists());
        long inspectionId = body(perform(post("/api/operations/rentals/" + rentalId + "/inspection"), technician, null)
                .andExpect(status().isCreated())).get("id").asLong();
        damage(inspectionId, technician, 1).andExpect(status().isCreated());
        damage(inspectionId, technician, 3)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.damages.length()").value(2));

        perform(post("/api/operations/inspections/" + inspectionId + "/finish"), technician,
                Map.of("sanitized", true, "sendToRepair", false))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("DAMAGED"))
                .andExpect(jsonPath("$.deposit").value(4900.00))
                .andExpect(jsonPath("$.damages").value(2000.00))
                .andExpect(jsonPath("$.refund").value(1700.00))
                .andExpect(jsonPath("$.debt").value(0));

        assertThat(rentalStatus(rentalId)).isEqualTo("CLOSED");
        assertThat(unitStatus(rentalId)).isEqualTo("READY");
        assertThat(outbox("PAYMENT", "REFUND_PAYMENT", rentalId).get("amount")).isEqualTo("1700.00");
        assertThat(jdbc.queryForList("""
                SELECT payload ->> 'event_type' FROM sharely_core.outbox_event
                WHERE target = 'RATING' AND payload ->> 'rental_id' = ? ORDER BY id""", String.class,
                String.valueOf(rentalId))).containsExactly("OVERDUE", "DIRT", "MINOR_DAMAGE");
        damage(inspectionId, technician, 2).andExpect(status().isConflict());
    }

    @Test
    void deductionsAboveDepositCreateDebtAndUnitGoesToRepair() throws Exception {
        long rentalId = book(10, 3, 0, 0);
        pay(rentalId);
        String code = jdbc.queryForObject("SELECT pickup_code FROM sharely_core.rental WHERE id = ?", String.class,
                rentalId);
        String employee = login(EMPLOYEE_POINT_3, SEED_PASSWORD);
        issue(rentalId, employee, code).andExpect(status().isOk());
        perform(post("/api/operations/rentals/" + rentalId + "/return"), employee, Map.of("completeness", "Палатка"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overdueDays").value(0));

        String technician = login(TECHNICIAN_POINT_3, SEED_PASSWORD);
        long inspectionId = body(perform(post("/api/operations/rentals/" + rentalId + "/inspection"), technician, null)
                .andExpect(status().isCreated())).get("id").asLong();
        damage(inspectionId, technician, 6).andExpect(status().isCreated());
        perform(post("/api/operations/inspections/" + inspectionId + "/finish"), technician,
                Map.of("sanitized", false, "sendToRepair", true))
                .andExpect(status().isBadRequest());
        perform(post("/api/operations/inspections/" + inspectionId + "/finish"), technician,
                Map.of("sanitized", true, "sendToRepair", true))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value("REPAIR"))
                .andExpect(jsonPath("$.refund").value(0))
                .andExpect(jsonPath("$.debt").value(8500.00));

        assertThat(unitStatus(rentalId)).isEqualTo("REPAIR");
        assertThat(outboxCount("PAYMENT", "REFUND_PAYMENT", rentalId)).isZero();
        assertThat(jdbc.queryForObject("SELECT debt FROM sharely_core.client_profile WHERE id = ?", BigDecimal.class,
                CLIENT_ID)).isEqualByComparingTo("8500");

        long repairId = jdbc.queryForObject("SELECT id FROM sharely_core.repair WHERE inspection_id = ?", Long.class,
                inspectionId);
        perform(post("/api/operations/repairs/" + repairId + "/complete"), technician,
                Map.of("cost", 1500, "workDone", "Заменены дуги тента"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unitStatus").value("READY"))
                .andExpect(jsonPath("$.cost").value(1500));
        assertThat(unitStatus(rentalId)).isEqualTo("READY");
    }

    @Test
    void noShowHoldsOneDayAndLowersRating() throws Exception {
        long rentalId = book(1, 2, 0, 1);
        BigDecimal paid = pay(rentalId);
        jdbc.update("UPDATE sharely_core.rental SET start_date = ?, end_date = ? WHERE id = ?",
                today.minusDays(1), today, rentalId);
        BigDecimal dayCost = jdbc.queryForObject(
                "SELECT ROUND(rent_amount / 2, 2) FROM sharely_core.rental WHERE id = ?", BigDecimal.class, rentalId);

        assertThat(automation.markNoShows()).isGreaterThanOrEqualTo(1);

        assertThat(rentalStatus(rentalId)).isEqualTo("NO_SHOW");
        assertThat(new BigDecimal((String) outbox("PAYMENT", "REFUND_PAYMENT", rentalId).get("amount")))
                .isEqualByComparingTo(paid.subtract(dayCost));
        assertThat(outbox("RATING", "RATING_CHANGE", rentalId)).containsEntry("event_type", "NO_SHOW");
    }

    @Test
    void clientWhoDoesNotReturnEquipmentIsBlockedOnce() throws Exception {
        long rentalId = book(6, 3, 0, 1);
        pay(rentalId);
        String code = jdbc.queryForObject("SELECT pickup_code FROM sharely_core.rental WHERE id = ?", String.class,
                rentalId);
        issue(rentalId, login(EMPLOYEE_POINT_3, SEED_PASSWORD), code).andExpect(status().isOk());
        jdbc.update("UPDATE sharely_core.rental SET start_date = ?, end_date = ?, status = 'OVERDUE' WHERE id = ?",
                today.minusDays(8), today.minusDays(5), rentalId);

        assertThat(automation.blockNotReturned()).isEqualTo(1);
        assertThat(automation.blockNotReturned()).isZero();

        assertThat(outbox("RATING", "RATING_CHANGE", rentalId)).containsEntry("event_type", "NOT_RETURNED");
        assertThat(jdbc.queryForObject("""
                SELECT booking_blocked_until > NOW() + INTERVAL '1 year' FROM sharely_core.client_profile WHERE id = ?""",
                Boolean.class, CLIENT_ID)).isTrue();
        jdbc.update("UPDATE sharely_core.equipment_unit SET status = 'READY' WHERE id = "
                + "(SELECT unit_id FROM sharely_core.rental WHERE id = ?)", rentalId);
    }

    private long book(long modelId, long pointId, int startOffset, int endOffset) throws Exception {
        return book(CLIENT, modelId, pointId, startOffset, endOffset);
    }

    private long issued(long modelId, long pointId, String employee) throws Exception {
        long rentalId = book(modelId, pointId, 0, 1);
        pay(rentalId);
        String code = jdbc.queryForObject("SELECT pickup_code FROM sharely_core.rental WHERE id = ?", String.class,
                rentalId);
        issue(rentalId, login(employee, SEED_PASSWORD), code).andExpect(status().isOk());
        return rentalId;
    }

    private long lastPaymentEventId(long rentalId) {
        return jdbc.queryForObject("""
                SELECT MAX(id) FROM sharely_core.outbox_event
                WHERE event_type = 'CREATE_PAYMENT' AND payload ->> 'rental_id' = ?""", Long.class,
                String.valueOf(rentalId));
    }

    private void paySpecific(long rentalId, String type, BigDecimal amount, long eventId) {
        jdbc.update("""
                INSERT INTO sharely_payment.payment (rental_id, type, amount, status, stripe_payment_id, idempotency_key)
                VALUES (?, ?, ?, 'SUCCEEDED', ?, ?)""", rentalId, type, amount, "pi_x_" + eventId, "outbox-" + eventId);
    }
}
