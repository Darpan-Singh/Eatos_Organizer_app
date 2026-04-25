import Foundation

/**
 * UserDefaults wrapper for managing app preferences on iOS
 * Handles authentication tokens, tenant information, and session data
 */
class PreferencesManager {
    static let shared = PreferencesManager()
    
    private let defaults = UserDefaults.standard
    
    // Keys
    private struct Keys {
        static let authToken = "auth_token"
        static let tenantId = "tenant_id"
        static let tenantPhone = "tenant_phone"
        static let tenantToken = "tenant_token"
        static let tenantName = "tenant_name"
        static let tenantEmail = "tenant_email"
        static let tenantType = "tenant_type"
        static let tenantPlan = "tenant_plan"
        static let tenantStatus = "tenant_status"
        static let isLoggedIn = "is_logged_in"
    }
    
    // MARK: - Auth Token
    
    func saveAuthToken(_ token: String) {
        defaults.set(token, forKey: Keys.authToken)
    }
    
    func getAuthToken() -> String? {
        return defaults.string(forKey: Keys.authToken)
    }
    
    func clearAuthToken() {
        defaults.removeObject(forKey: Keys.authToken)
    }
    
    // MARK: - Tenant Information
    
    func saveTenantId(_ tenantId: String) {
        defaults.set(tenantId, forKey: Keys.tenantId)
    }
    
    func getTenantId() -> String? {
        return defaults.string(forKey: Keys.tenantId)
    }
    
    func saveTenantPhone(_ phone: String) {
        defaults.set(phone, forKey: Keys.tenantPhone)
    }
    
    func getTenantPhone() -> String? {
        return defaults.string(forKey: Keys.tenantPhone)
    }
    
    func saveTenantInfo(tenantId: String, phone: String) {
        saveTenantId(tenantId)
        saveTenantPhone(phone)
    }
    
    func saveTenantLoginData(tenantId: String, token: String, name: String, email: String, phone: String, type: String, plan: String, status: String) {
        defaults.set(tenantId, forKey: Keys.tenantId)
        defaults.set(token, forKey: Keys.tenantToken)
        defaults.set(name, forKey: Keys.tenantName)
        defaults.set(email, forKey: Keys.tenantEmail)
        defaults.set(phone, forKey: Keys.tenantPhone)
        defaults.set(type, forKey: Keys.tenantType)
        defaults.set(plan, forKey: Keys.tenantPlan)
        defaults.set(status, forKey: Keys.tenantStatus)
    }
    
    func getTenantToken() -> String? {
        return defaults.string(forKey: Keys.tenantToken)
    }
    
    func getTenantName() -> String? {
        return defaults.string(forKey: Keys.tenantName)
    }
    
    func getTenantEmail() -> String? {
        return defaults.string(forKey: Keys.tenantEmail)
    }
    
    func getTenantType() -> String? {
        return defaults.string(forKey: Keys.tenantType)
    }
    
    func getTenantPlan() -> String? {
        return defaults.string(forKey: Keys.tenantPlan)
    }
    
    func getTenantStatus() -> String? {
        return defaults.string(forKey: Keys.tenantStatus)
    }
    
    // MARK: - Login Status
    
    func setLoggedIn(_ value: Bool) {
        defaults.set(value, forKey: Keys.isLoggedIn)
    }
    
    func isLoggedIn() -> Bool {
        return defaults.bool(forKey: Keys.isLoggedIn)
    }
    
    // MARK: - Cleanup
    
    func clearAllData() {
        defaults.removeObject(forKey: Keys.authToken)
        defaults.removeObject(forKey: Keys.tenantId)
        defaults.removeObject(forKey: Keys.tenantPhone)
        defaults.removeObject(forKey: Keys.tenantToken)
        defaults.removeObject(forKey: Keys.tenantName)
        defaults.removeObject(forKey: Keys.tenantEmail)
        defaults.removeObject(forKey: Keys.tenantType)
        defaults.removeObject(forKey: Keys.tenantPlan)
        defaults.removeObject(forKey: Keys.tenantStatus)
        defaults.removeObject(forKey: Keys.isLoggedIn)
    }
}
