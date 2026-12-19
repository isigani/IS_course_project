import { Navigate, Route, Routes } from 'react-router-dom';
import { RequireAuth } from './auth';
import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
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
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/booked" element={<RequireAuth><BookedPage /></RequireAuth>} />
      <Route path="/buyout" element={<RequireAuth><BuyoutPage /></RequireAuth>} />
      <Route path="/buyout-done" element={<RequireAuth><BuyoutDonePage /></RequireAuth>} />
      <Route path="/cancel" element={<RequireAuth><CancelPage /></RequireAuth>} />
      <Route path="/cancel-done" element={<RequireAuth><CancelDonePage /></RequireAuth>} />
      <Route path="/catalog-scrolled" element={<CatalogScrolledPage />} />
      <Route path="/category" element={<CategoryPage />} />
      <Route path="/checkout-pay" element={<RequireAuth><CheckoutPayPage /></RequireAuth>} />
      <Route path="/checkout-pickup" element={<RequireAuth><CheckoutPickupPage /></RequireAuth>} />
      <Route path="/checkout-receive" element={<RequireAuth><CheckoutReceivePage /></RequireAuth>} />
      <Route path="/dispute" element={<RequireAuth><DisputePage /></RequireAuth>} />
      <Route path="/dispute-sent" element={<RequireAuth><DisputeSentPage /></RequireAuth>} />
      <Route path="/help" element={<HelpPage />} />
      <Route path="/help-article" element={<HelpArticlePage />} />
      <Route path="/help-points" element={<HelpPointsPage />} />
      <Route path="/map" element={<MapPage />} />
      <Route path="/model" element={<ModelPage />} />
      <Route path="/model-busy" element={<ModelBusyPage />} />
      <Route path="/notifications" element={<RequireAuth><NotificationsPage /></RequireAuth>} />
      <Route path="/order-active" element={<RequireAuth><OrderActivePage /></RequireAuth>} />
      <Route path="/order-active-vr" element={<RequireAuth><OrderActiveVrPage /></RequireAuth>} />
      <Route path="/order-booking" element={<RequireAuth><OrderBookingPage /></RequireAuth>} />
      <Route path="/order-inspect" element={<RequireAuth><OrderInspectPage /></RequireAuth>} />
      <Route path="/pay-error" element={<RequireAuth><PayErrorPage /></RequireAuth>} />
      <Route path="/payments" element={<RequireAuth><PaymentsPage /></RequireAuth>} />
      <Route path="/profile" element={<RequireAuth><ProfilePage /></RequireAuth>} />
      <Route path="/profile-verify" element={<RequireAuth><ProfileVerifyPage /></RequireAuth>} />
      <Route path="/rentals" element={<RequireAuth><RentalsPage /></RequireAuth>} />
      <Route path="/rentals-bookings" element={<RequireAuth><RentalsBookingsPage /></RequireAuth>} />
      <Route path="/rentals-history" element={<RequireAuth><RentalsHistoryPage /></RequireAuth>} />
      <Route path="/reschedule" element={<RequireAuth><ReschedulePage /></RequireAuth>} />
      <Route path="/result-damage" element={<RequireAuth><ResultDamagePage /></RequireAuth>} />
      <Route path="/result-ok" element={<RequireAuth><ResultOkPage /></RequireAuth>} />
      <Route path="/return" element={<RequireAuth><ReturnPage /></RequireAuth>} />
      <Route path="/return-code" element={<RequireAuth><ReturnCodePage /></RequireAuth>} />
      <Route path="/search" element={<SearchPage />} />
      <Route path="/signup-code" element={<RequireAuth><SignupCodePage /></RequireAuth>} />
      <Route path="/signup-done" element={<RequireAuth><SignupDonePage /></RequireAuth>} />
      <Route path="/signup-name" element={<Navigate to="/register" replace />} />
      <Route path="/signup-phone" element={<Navigate to="/register" replace />} />
      <Route path="/staff-accept" element={<RequireAuth staff><StaffAcceptPage /></RequireAuth>} />
      <Route path="/staff-inspect" element={<RequireAuth staff><StaffInspectPage /></RequireAuth>} />
      <Route path="/staff-issue" element={<RequireAuth staff><StaffIssuePage /></RequireAuth>} />
      <Route path="/staff-items" element={<RequireAuth staff><StaffItemsPage /></RequireAuth>} />
      <Route path="/trust" element={<RequireAuth><TrustPage /></RequireAuth>} />
      <Route path="/verify-consent" element={<RequireAuth><VerifyConsentPage /></RequireAuth>} />
      <Route path="/verify-done" element={<RequireAuth><VerifyDonePage /></RequireAuth>} />
      <Route path="*" element={<CatalogPage />} />
    </Routes>
  );
}
