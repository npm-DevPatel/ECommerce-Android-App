package com.example.ecommerceapp.models;

public class MpesaResponse {
    private boolean success;
    private String message;
    private MpesaData data;

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public MpesaData getData() {
        return data;
    }

    public void setData(MpesaData data) {
        this.data = data;
    }

    public static class MpesaData {
        private String merchantRequestId;
        private String checkoutRequestId;
        private String responseCode;
        private String responseDescription;
        private String customerMessage;

        public String getMerchantRequestId() {
            return merchantRequestId;
        }

        public void setMerchantRequestId(String merchantRequestId) {
            this.merchantRequestId = merchantRequestId;
        }

        public String getCheckoutRequestId() {
            return checkoutRequestId;
        }

        public void setCheckoutRequestId(String checkoutRequestId) {
            this.checkoutRequestId = checkoutRequestId;
        }

        public String getResponseCode() {
            return responseCode;
        }

        public void setResponseCode(String responseCode) {
            this.responseCode = responseCode;
        }

        public String getResponseDescription() {
            return responseDescription;
        }

        public void setResponseDescription(String responseDescription) {
            this.responseDescription = responseDescription;
        }

        public String getCustomerMessage() {
            return customerMessage;
        }

        public void setCustomerMessage(String customerMessage) {
            this.customerMessage = customerMessage;
        }
    }
}