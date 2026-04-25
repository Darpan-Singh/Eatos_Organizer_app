import Foundation

struct TenantRegistrationRequest: Codable {
    let phone: String
    let tenantId: String
}

struct TenantRegistrationResponse: Codable {
    let success: Bool
    let message: String
    let data: TenantData?
    
    enum CodingKeys: String, CodingKey {
        case success
        case message
        case data
    }
}

struct TenantData: Codable {
    let tenantId: String?
    let name: String?
    let phone: String?
    
    enum CodingKeys: String, CodingKey {
        case tenantId
        case name
        case phone
    }
}

struct OTPVerificationRequest: Codable {
    let phone: String
    let tenantId: String
    let code: String
}

struct OTPVerificationResponse: Codable {
    let success: Bool
    let message: String
    let data: TenantData?
    
    enum CodingKeys: String, CodingKey {
        case success
        case message
        case data
    }
}

struct TenantLoginRequest: Codable {
    let phone: String
    let tenantId: String
}

struct TenantLoginResponse: Codable {
    let success: Bool
    let message: String
    let data: TenantLoginData?
    
    enum CodingKeys: String, CodingKey {
        case success
        case message
        case data
    }
}

struct TenantLoginData: Codable {
    let tenantId: String?
    let name: String?
    let email: String?
    let phone: String?
    let type: String?
    let plan: String?
    let status: String?
    let token: String?
    let tokenType: String?
    let expiresIn: String?
    
    enum CodingKeys: String, CodingKey {
        case tenantId
        case name
        case email
        case phone
        case type
        case plan
        case status
        case token
        case tokenType
        case expiresIn
    }
}

class TenantService {
    static let shared = TenantService()
    
    private let baseURL = ApiConstants.BASE_URL
    
    /**
     * Register or login a tenant
     */
    func registerOrLoginTenant(phone: String, tenantId: String) async throws -> TenantRegistrationResponse {
        let url = URL(string: "\(baseURL)/api/tenant/register-or-login")!
        
        let request = TenantRegistrationRequest(phone: phone, tenantId: tenantId)
        
        var urlRequest = URLRequest(url: url)
        urlRequest.httpMethod = "POST"
        urlRequest.setValue("application/json", forHTTPHeaderField: "Content-Type")
        urlRequest.httpBody = try JSONEncoder().encode(request)
        
        let (data, response) = try await URLSession.shared.data(for: urlRequest)
        
        guard let httpResponse = response as? HTTPURLResponse,
              (200...299).contains(httpResponse.statusCode) else {
            throw NSError(domain: "TenantService", code: -1, userInfo: [NSLocalizedDescriptionKey: "Invalid response"])
        }
        
        let decodedResponse = try JSONDecoder().decode(TenantRegistrationResponse.self, from: data)
        return decodedResponse
    }
    
    /**
     * Verify OTP and complete tenant registration
     */
    func verifyOTPAndRegister(phone: String, tenantId: String, code: String) async throws -> OTPVerificationResponse {
        let url = URL(string: "\(baseURL)/api/tenant/verify-otp-and-register")!
        
        let request = OTPVerificationRequest(phone: phone, tenantId: tenantId, code: code)
        
        var urlRequest = URLRequest(url: url)
        urlRequest.httpMethod = "POST"
        urlRequest.setValue("application/json", forHTTPHeaderField: "Content-Type")
        urlRequest.httpBody = try JSONEncoder().encode(request)
        
        let (data, response) = try await URLSession.shared.data(for: urlRequest)
        
        guard let httpResponse = response as? HTTPURLResponse,
              (200...299).contains(httpResponse.statusCode) else {
            throw NSError(domain: "TenantService", code: -1, userInfo: [NSLocalizedDescriptionKey: "Invalid response"])
        }
        
        let decodedResponse = try JSONDecoder().decode(OTPVerificationResponse.self, from: data)
        return decodedResponse
    }
    
    /**
     * Login a tenant with phone and tenantId
     */
    func loginTenant(phone: String, tenantId: String) async throws -> TenantLoginResponse {
        let url = URL(string: "\(baseURL)/api/tenant/login")!
        
        let request = TenantLoginRequest(phone: phone, tenantId: tenantId)
        
        var urlRequest = URLRequest(url: url)
        urlRequest.httpMethod = "POST"
        urlRequest.setValue("application/json", forHTTPHeaderField: "Content-Type")
        urlRequest.httpBody = try JSONEncoder().encode(request)
        
        let (data, response) = try await URLSession.shared.data(for: urlRequest)
        
        guard let httpResponse = response as? HTTPURLResponse,
              (200...299).contains(httpResponse.statusCode) else {
            throw NSError(domain: "TenantService", code: -1, userInfo: [NSLocalizedDescriptionKey: "Invalid response"])
        }
        
        let decodedResponse = try JSONDecoder().decode(TenantLoginResponse.self, from: data)
        return decodedResponse
    }
}
