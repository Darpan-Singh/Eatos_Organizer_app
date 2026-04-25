import axios from 'axios';

const BASE_URL = ApiConstants.BASE_URL;

/**
 * Allocate a new tenant ID.
 * @returns A promise resolving to the allocated tenant ID.
 */
export async function allocateTenantId() {
    try {
        const response = await axios.post(`${BASE_URL}/api/tenant/allocate-id`);
        return response.data.tenantId;
    } catch (error) {
        console.error('Error allocating tenant ID:', error);
        throw error;
    }
}

/**
 * Register or login a guest with phone number and tenant ID to get OTP.
 * @param phone - The guest's phone number.
 * @param tenantId - The tenant ID.
 * @returns A promise resolving to the OTP response.
 */
export async function registerOrLoginGuest(phone: string, tenantId: string) {
    try {
        const response = await axios.post(
            `${BASE_URL}/api/tenant/register-or-login`,
            {
                phone,
                tenantId,
            }
        );
        return response.data;
    } catch (error) {
        console.error('Error registering/logging in guest:', error);
        throw error;
    }
}

/**
 * Verify OTP and register guest.
 * @param phone - The guest's phone number.
 * @param tenantId - The tenant ID.
 * @param code - The OTP code received by the guest.
 * @returns A promise resolving to the verification response with guest token.
 * 
 * NOTE: After calling this function, store the token using:
 * preferencesManager.saveTemporaryGuestToken(response.token)
 * The token will be automatically cleared after 2 minutes.
 */
export async function verifyOtpAndRegister(phone: string, tenantId: string, code: string) {
    try {
        const response = await axios.post(
            `${BASE_URL}/api/tenant/verify-otp-and-register`,
            {
                phone,
                tenantId,
                code,
            }
        );
        return response.data;
    } catch (error) {
        console.error('Error verifying OTP and registering guest:', error);
        throw error;
    }
}
