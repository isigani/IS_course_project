import { Route, Routes } from 'react-router-dom';
import BookedPage from './pages/BookedPage';
import BuyoutDonePage from './pages/BuyoutDonePage';
import BuyoutPage from './pages/BuyoutPage';
import CancelDonePage from './pages/CancelDonePage';
import CancelPage from './pages/CancelPage';
import CatalogScrolledPage from './pages/CatalogScrolledPage';
import CatalogPage from './pages/CatalogPage';
import CategoryPage from './pages/CategoryPage';
import CheckoutPayPage from './pages/CheckoutPayPage';
import CheckoutPickupPage from './pages/CheckoutPickupPage';
import CheckoutReceivePage from './pages/CheckoutReceivePage';
import DisputeSentPage from './pages/DisputeSentPage';
import DisputePage from './pages/DisputePage';
import HelpArticlePage from './pages/HelpArticlePage';
import HelpPointsPage from './pages/HelpPointsPage';
import HelpPage from './pages/HelpPage';
import MapPage from './pages/MapPage';
import ModelBusyPage from './pages/ModelBusyPage';
import ModelPage from './pages/ModelPage';
import NotificationsPage from './pages/NotificationsPage';
import OrderActiveVrPage from './pages/OrderActiveVrPage';
import OrderActivePage from './pages/OrderActivePage';
import OrderBookingPage from './pages/OrderBookingPage';
import OrderInspectPage from './pages/OrderInspectPage';
import PayErrorPage from './pages/PayErrorPage';
import PaymentsPage from './pages/PaymentsPage';
import ProfileVerifyPage from './pages/ProfileVerifyPage';
import ProfilePage from './pages/ProfilePage';
import RentalsBookingsPage from './pages/RentalsBookingsPage';
import RentalsHistoryPage from './pages/RentalsHistoryPage';
import RentalsPage from './pages/RentalsPage';
import ReschedulePage from './pages/ReschedulePage';
import ResultDamagePage from './pages/ResultDamagePage';
import ResultOkPage from './pages/ResultOkPage';
import ReturnCodePage from './pages/ReturnCodePage';
import ReturnPage from './pages/ReturnPage';
import SearchPage from './pages/SearchPage';
import SignupCodePage from './pages/SignupCodePage';
import SignupDonePage from './pages/SignupDonePage';
import SignupNamePage from './pages/SignupNamePage';
import SignupPhonePage from './pages/SignupPhonePage';
import StaffAcceptPage from './pages/StaffAcceptPage';
import StaffInspectPage from './pages/StaffInspectPage';
import StaffIssuePage from './pages/StaffIssuePage';
import StaffItemsPage from './pages/StaffItemsPage';
import TrustPage from './pages/TrustPage';
import VerifyConsentPage from './pages/VerifyConsentPage';
import VerifyDonePage from './pages/VerifyDonePage';

export default function App() {
  return (
    <Routes>
      <Route path="/" element={<CatalogPage />} />
      <Route path="/booked" element={<BookedPage />} />
      <Route path="/buyout" element={<BuyoutPage />} />
      <Route path="/buyout-done" element={<BuyoutDonePage />} />
      <Route path="/cancel" element={<CancelPage />} />
      <Route path="/cancel-done" element={<CancelDonePage />} />
      <Route path="/catalog-scrolled" element={<CatalogScrolledPage />} />
      <Route path="/category" element={<CategoryPage />} />
      <Route path="/checkout-pay" element={<CheckoutPayPage />} />
      <Route path="/checkout-pickup" element={<CheckoutPickupPage />} />
      <Route path="/checkout-receive" element={<CheckoutReceivePage />} />
      <Route path="/dispute" element={<DisputePage />} />
      <Route path="/dispute-sent" element={<DisputeSentPage />} />
      <Route path="/help" element={<HelpPage />} />
      <Route path="/help-article" element={<HelpArticlePage />} />
      <Route path="/help-points" element={<HelpPointsPage />} />
      <Route path="/map" element={<MapPage />} />
      <Route path="/model" element={<ModelPage />} />
      <Route path="/model-busy" element={<ModelBusyPage />} />
      <Route path="/notifications" element={<NotificationsPage />} />
      <Route path="/order-active" element={<OrderActivePage />} />
      <Route path="/order-active-vr" element={<OrderActiveVrPage />} />
      <Route path="/order-booking" element={<OrderBookingPage />} />
      <Route path="/order-inspect" element={<OrderInspectPage />} />
      <Route path="/pay-error" element={<PayErrorPage />} />
      <Route path="/payments" element={<PaymentsPage />} />
      <Route path="/profile" element={<ProfilePage />} />
      <Route path="/profile-verify" element={<ProfileVerifyPage />} />
      <Route path="/rentals" element={<RentalsPage />} />
      <Route path="/rentals-bookings" element={<RentalsBookingsPage />} />
      <Route path="/rentals-history" element={<RentalsHistoryPage />} />
      <Route path="/reschedule" element={<ReschedulePage />} />
      <Route path="/result-damage" element={<ResultDamagePage />} />
      <Route path="/result-ok" element={<ResultOkPage />} />
      <Route path="/return" element={<ReturnPage />} />
      <Route path="/return-code" element={<ReturnCodePage />} />
      <Route path="/search" element={<SearchPage />} />
      <Route path="/signup-code" element={<SignupCodePage />} />
      <Route path="/signup-done" element={<SignupDonePage />} />
      <Route path="/signup-name" element={<SignupNamePage />} />
      <Route path="/signup-phone" element={<SignupPhonePage />} />
      <Route path="/staff-accept" element={<StaffAcceptPage />} />
      <Route path="/staff-inspect" element={<StaffInspectPage />} />
      <Route path="/staff-issue" element={<StaffIssuePage />} />
      <Route path="/staff-items" element={<StaffItemsPage />} />
      <Route path="/trust" element={<TrustPage />} />
      <Route path="/verify-consent" element={<VerifyConsentPage />} />
      <Route path="/verify-done" element={<VerifyDonePage />} />
      <Route path="*" element={<CatalogPage />} />
    </Routes>
  );
}
