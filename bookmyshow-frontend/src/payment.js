import api from "./api"

/**
 * Pays for a PENDING booking, then CONFIRMS it with the backend
 */

export async function payForBooking(booking){

    const mode = booking.paymentMode || (booking.paymentOrderId?.startsWith('order_mock') ? 'MOCK' : 'RAZORPAY')


    const confirm = async (paymentId,signature) => {
        const res = await api.post(`/api/bookings/${booking.bookingId}`,
            {paymentId,signature}
        )
        return res.data;
    }

    if(mode == 'MOCK'){
        return confirm('pay_mock_'+Date.now(),'mock')
    }

    return new Promise((resolve,reject)=>{
        const rzp = new window.Razorpay({
            key:booking.razorpaykeyId || import.meta.env.VITE_RAZORPAY_KEY_ID,
            amount: Math.round(Number(booking.amount) * 100),
            currency: 'INR',
            name: 'BookMyShowApp',
            description: `${booking.movieTitle} - ${booking.seats}`,
            order_id: booking.paymentOrderId,
            handler: async(r)=>{
                try {
                    resolve(await confirm(r.razorpay_payment_id,r.razorpay_signature))
                } catch (error) {
                    reject(e);
                }
            },
            model:{ondismiss: ()=> reject(new Error('Payment cancelled'))}
        })

        rzp.open();
    
    })

}