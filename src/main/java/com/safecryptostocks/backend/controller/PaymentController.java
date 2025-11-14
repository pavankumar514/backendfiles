package com.safecryptostocks.backend.controller;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.safecryptostocks.backend.security.TokenUtil;
import com.safecryptostocks.backend.service.WalletService;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {

    @Autowired
    private TokenUtil tokenUtil;

    @Autowired
    private WalletService walletService;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    /**
     * ✅ Step 1: Create Razorpay Order
     */
    @PostMapping("/create-order")
    public ResponseEntity<?> createOrder(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Map<String, Object> payload) {
        try {
            String token = authorization.replace("Bearer ", "").trim();
            if (!tokenUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
            }

            String email = tokenUtil.extractEmail(token);
            BigDecimal amount = new BigDecimal(String.valueOf(payload.get("amount")));

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                return ResponseEntity.badRequest().body("Amount must be greater than 0");
            }

            // ✅ Initialize Razorpay client using your keys
            RazorpayClient razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);

            // ✅ Build order payload
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amount.multiply(BigDecimal.valueOf(100))); // amount in paise
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "rcpt_" + System.currentTimeMillis());
            orderRequest.put("payment_capture", 1);

            // ✅ Create Razorpay order
            Order order = razorpayClient.orders.create(orderRequest);

            // ✅ Prepare response for frontend
            Map<String, Object> response = new HashMap<>();
            response.put("orderId", order.get("id"));
            response.put("amount", order.get("amount"));
            response.put("currency", order.get("currency"));
            response.put("key", razorpayKeyId);
            response.put("email", email);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Error creating Razorpay order: " + e.getMessage());
        }
    }

    /**
     * ✅ Step 2: Verify Payment and Credit Wallet
     */
    @PostMapping("/verify")
    public ResponseEntity<?> verifyPayment(
            @RequestHeader("Authorization") String authorization,
            @RequestBody Map<String, String> payload) {
        try {
            String token = authorization.replace("Bearer ", "").trim();
            if (!tokenUtil.validateToken(token)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token");
            }

            String email = tokenUtil.extractEmail(token);
            String orderId = payload.get("razorpay_order_id");
            String paymentId = payload.get("razorpay_payment_id");
            String signature = payload.get("razorpay_signature");
            BigDecimal amount = new BigDecimal(payload.getOrDefault("amount", "0"));

            if (orderId == null || paymentId == null || signature == null) {
                return ResponseEntity.badRequest().body("Missing payment details");
            }

            // ✅ Generate server-side HMAC signature
            String generatedSignature = generateHmac(orderId + "|" + paymentId, razorpayKeySecret);

            if (generatedSignature.equals(signature)) {
                // ✅ Signature valid — credit wallet
                walletService.addFunds(email, amount);
                return ResponseEntity.ok("✅ Payment verified and wallet credited successfully!");
            } else {
                return ResponseEntity.badRequest().body("❌ Invalid payment signature.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Payment verification failed: " + e.getMessage());
        }
    }

    /**
     * 🔐 Generate HMAC SHA256 signature
     */
    private String generateHmac(String data, String secret) throws Exception {
        Mac sha256Hmac = Mac.getInstance("HmacSHA256");
        SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        sha256Hmac.init(keySpec);
        byte[] hash = sha256Hmac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
