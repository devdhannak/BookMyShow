import api from "./api.js";

/**
 * Pays for a PENDING booking, then CONFIRMS it with the backend
 */

export async function payForBooking(booking) {
  const mode = booking.paymentMode
    || (booking.paymentOrderId?.startsWith("order_mock") ? "MOCK" : "RAZORPAY");

  const confirm = async (paymentId, signature) => {
    const response = await api.post(
      `/api/v1/bookings/${booking.bookingId}/confirm`,
      { paymentId, signature },
    );
    return response.data;
  };

  if (mode === "MOCK") {
    return confirm(`pay_mock_${Date.now()}`, "mock");
  }

  if (!window.Razorpay) {
    throw new Error("Payment checkout could not be loaded. Please try again.");
  }

  return new Promise((resolve, reject) => {
    const checkout = new window.Razorpay({
      key: booking.paymentGatewayKeyId || import.meta.env.VITE_RAZORPAY_KEY_ID,
      amount: Math.round(Number(booking.amount) * 100),
      currency: "INR",
      name: "BookMyShow",
      description: `${booking.movieTitle} · ${booking.seats}`,
      order_id: booking.paymentOrderId,
      handler: async (payment) => {
        try {
          resolve(await confirm(payment.razorpay_payment_id, payment.razorpay_signature));
        } catch (error) {
          reject(error);
        }
      },
      modal: {
        ondismiss: () => reject(new Error("Payment cancelled.")),
      },
    });

    checkout.open();
  });
}