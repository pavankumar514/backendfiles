package com.safecryptostocks.backend.service;

import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

@Service
public class PaymentService {

    @Autowired
    private WalletService walletService;

    @Value("${razorpay.key.secret}")
    private String razorpaySecret;

    /**
     * ✅ Verifies Razorpay signature & credits wallet if valid
     */
    public boolean verifyAndCredit(Map<String, String> paymentData, String email, BigDecimal amount) {
        try {
            // Extract payment info
            String orderId = paymentData.get("razorpay_order_id");
            String paymentId = paymentData.get("razorpay_payment_id");
            String signature = paymentData.get("razorpay_signature");

            if (orderId == null || paymentId == null || signature == null) {
                throw new IllegalArgumentException("Missing payment details");
            }

            // ✅ Build JSON for new SDK method
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", orderId);
            attributes.put("razorpay_payment_id", paymentId);
            attributes.put("razorpay_signature", signature);

            // ✅ New method (only 2 parameters)
            boolean isValid = Utils.verifyPaymentSignature(attributes, razorpaySecret);

            if (isValid) {
                walletService.addFunds(email, amount);
                System.out.println("✅ Payment verified. Wallet credited for: " + email);
                return true;
            } else {
                System.out.println("❌ Invalid Razorpay signature. Payment rejected.");
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
