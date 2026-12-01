SET search_path TO sharely_core;

CREATE INDEX rental_unit_period_idx ON rental (unit_id, start_date, end_date);

CREATE INDEX rental_client_start_idx ON rental (client_id, start_date DESC);

CREATE INDEX rental_active_end_idx ON rental (end_date)
    WHERE status IN ('ACTIVE', 'OVERDUE');

CREATE INDEX rental_point_start_idx ON rental (point_id, start_date)
    WHERE status = 'CONFIRMED';

CREATE INDEX unit_model_point_status_idx ON equipment_unit (model_id, point_id, status);

CREATE INDEX unit_inspection_queue_idx ON equipment_unit (point_id)
    WHERE status = 'INSPECTION';

CREATE INDEX model_name_prefix_idx ON equipment_model (LOWER(name) varchar_pattern_ops);

CREATE INDEX transfer_to_point_idx ON transfer (to_point_id)
    WHERE status IN ('CREATED', 'SENT');
CREATE INDEX transfer_from_point_idx ON transfer (from_point_id)
    WHERE status IN ('CREATED', 'SENT');

CREATE INDEX act_photo_act_idx ON act_photo (act_id);

CREATE INDEX outbox_pending_idx ON outbox_event (next_attempt_at)
    WHERE status = 'NEW';

CREATE INDEX payment_rental_idx ON sharely_payment.payment (rental_id);
CREATE INDEX payment_refund_of_idx ON sharely_payment.payment (refund_of_id)
    WHERE refund_of_id IS NOT NULL;
CREATE INDEX payment_created_brin ON sharely_payment.payment USING brin (created_at);

CREATE INDEX rating_event_client_idx ON sharely_rating.rating_event (client_id);
CREATE INDEX rating_event_rental_idx ON sharely_rating.rating_event (rental_id);

CREATE INDEX notification_user_idx ON sharely_notify.notification (user_id, created_at DESC);

RESET search_path;
