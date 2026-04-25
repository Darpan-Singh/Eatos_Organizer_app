import SwiftUI

struct EventDetailView: View {
    let event: EventItem
    
    @State private var phoneNumber = ""
    @State private var otpCode = ""
    @State private var isLoading = false
    @State private var errorMessage = ""
    @State private var showPhoneInput = false
    @State private var showOTPInput = false
    @State private var isVerified = false

    private var isActive: Bool { event.status.lowercased() == "active" }
    private let brandBlue = Color(red: 0.31, green: 0.557, blue: 1.0)
    private let accentGreen = Color(red: 0.0, green: 0.784, blue: 0.325)
    private let accentOrange = Color(red: 1.0, green: 0.596, blue: 0.0)
    private let bgPrimary = Color(red: 0.031, green: 0.055, blue: 0.102)
    private let textSecondary = Color(red: 0.541, green: 0.608, blue: 0.690)
    private let textMuted = Color(red: 0.29, green: 0.333, blue: 0.376)

    var body: some View {
        ZStack(alignment: .bottom) {
            bgPrimary.ignoresSafeArea()

            ScrollView {
                VStack(alignment: .leading, spacing: 0) {

                    // ── Event name + status ──
                    VStack(alignment: .leading, spacing: 10) {
                        HStack(alignment: .top) {
                            Text(event.eventName)
                                .font(.system(size: 22, weight: .bold))
                                .foregroundColor(.white)
                                .frame(maxWidth: .infinity, alignment: .leading)
                            Text(event.status.uppercased())
                                .font(.system(size: 11, weight: .bold))
                                .foregroundColor(isActive ? accentGreen : accentOrange)
                                .padding(.horizontal, 12)
                                .padding(.vertical, 5)
                                .background(
                                    Capsule().fill(isActive
                                        ? accentGreen.opacity(0.12)
                                        : accentOrange.opacity(0.12))
                                )
                        }
                    }
                    .padding(20)
                    .background(Color(red: 0.063, green: 0.098, blue: 0.161))

                    Divider().background(Color(white: 0.12))

                    // ── Details ──
                    VStack(alignment: .leading, spacing: 14) {
                        DetailRow(label: "Date", value: event.date, textSecondary: textSecondary, textMuted: textMuted)
                        if !event.location.isEmpty {
                            DetailRow(label: "Location", value: event.location, textSecondary: textSecondary, textMuted: textMuted)
                        }
                    }
                    .padding(20)

                    Divider().background(Color(white: 0.12))

                    // ── Description ──
                    VStack(alignment: .leading, spacing: 8) {
                        Text("DESCRIPTION")
                            .font(.system(size: 11, weight: .bold))
                            .foregroundColor(textMuted)
                            .kerning(1.0)

                        Text(event.description)
                            .font(.system(size: 14))
                            .foregroundColor(textSecondary)
                            .lineSpacing(5)
                    }
                    .padding(20)

                    // Bottom padding so content doesn't hide behind the button
                    Spacer().frame(height: 100)
                }
            }

            // ── Pinned CTA ──
            VStack(spacing: 0) {
                Divider().background(Color(white: 0.12))
                
                if isVerified {
                    // Show verified status and face check-in button
                    VStack(spacing: 12) {
                        HStack {
                            Image(systemName: "checkmark.circle.fill")
                                .foregroundColor(Color(red: 0.0, green: 0.784, blue: 0.325))
                            Text("OTP Verified Successfully!")
                                .font(.system(size: 14, weight: .semibold))
                                .foregroundColor(.white)
                        }
                        .padding(.top, 12)
                        
                        Button {
                            // Navigate to face check-in
                        } label: {
                            Label("Begin Face Check-In", systemImage: "faceid")
                                .font(.system(size: 16, weight: .semibold))
                                .frame(maxWidth: .infinity)
                                .frame(height: 52)
                        }
                        .buttonStyle(.borderedProminent)
                        .tint(Color(red: 0.31, green: 0.557, blue: 1.0))
                        .padding(16)
                    }
                    .background(Color(red: 0.063, green: 0.098, blue: 0.161))
                } else if showOTPInput {
                    // OTP input section
                    VStack(spacing: 12) {
                        TextField("Enter OTP code", text: $otpCode)
                            .textFieldStyle(.roundedBorder)
                            .keyboardType(.numberPad)
                            .padding(.horizontal, 16)
                            .padding(.top, 12)
                        
                        if !errorMessage.isEmpty {
                            Text(errorMessage)
                                .font(.system(size: 12))
                                .foregroundColor(.red)
                                .padding(.horizontal, 16)
                        }
                        
                        Button {
                            if otpCode.isEmpty {
                                errorMessage = "Please enter OTP"
                            } else {
                                verifyOTP()
                            }
                        } label: {
                            if isLoading {
                                ProgressView()
                                    .tint(.white)
                                    .frame(maxWidth: .infinity)
                                    .frame(height: 52)
                            } else {
                                Text("Verify OTP")
                                    .font(.system(size: 16, weight: .semibold))
                                    .frame(maxWidth: .infinity)
                                    .frame(height: 52)
                            }
                        }
                        .buttonStyle(.borderedProminent)
                        .tint(Color(red: 0.31, green: 0.557, blue: 1.0))
                        .padding(16)
                        .disabled(isLoading)
                    }
                    .background(Color(red: 0.063, green: 0.098, blue: 0.161))
                } else if showPhoneInput {
                    // Phone input section
                    VStack(spacing: 12) {
                        TextField("Enter phone number", text: $phoneNumber)
                            .textFieldStyle(.roundedBorder)
                            .keyboardType(.phonePad)
                            .padding(.horizontal, 16)
                            .padding(.top, 12)
                        
                        if !errorMessage.isEmpty {
                            Text(errorMessage)
                                .font(.system(size: 12))
                                .foregroundColor(.red)
                                .padding(.horizontal, 16)
                        }
                        
                        Button {
                            if phoneNumber.isEmpty {
                                errorMessage = "Please enter phone number"
                            } else {
                                registerTenant()
                            }
                        } label: {
                            if isLoading {
                                ProgressView()
                                    .tint(.white)
                                    .frame(maxWidth: .infinity)
                                    .frame(height: 52)
                            } else {
                                Text("Get OTP")
                                    .font(.system(size: 16, weight: .semibold))
                                    .frame(maxWidth: .infinity)
                                    .frame(height: 52)
                            }
                        }
                        .buttonStyle(.borderedProminent)
                        .tint(Color(red: 0.31, green: 0.557, blue: 1.0))
                        .padding(16)
                        .disabled(isLoading)
                    }
                    .background(Color(red: 0.063, green: 0.098, blue: 0.161))
                } else {
                    Button {
                        showPhoneInput = true
                    } label: {
                        Label("Begin Face Check-In", systemImage: "faceid")
                            .font(.system(size: 16, weight: .semibold))
                            .frame(maxWidth: .infinity)
                            .frame(height: 52)
                    }
                    .buttonStyle(.borderedProminent)
                    .tint(Color(red: 0.31, green: 0.557, blue: 1.0))
                    .padding(16)
                }
            }
            .background(Color(red: 0.063, green: 0.098, blue: 0.161))
        }
        .navigationTitle("Event Details")
        .navigationBarTitleDisplayMode(.inline)
    }
    
    // MARK: - Methods
    
    private func registerTenant() {
        isLoading = true
        errorMessage = ""
        
        Task {
            do {
                let tenantId = PreferencesManager.shared.getTenantId() ?? "restro_123"
                let response = try await TenantService.shared.registerOrLoginTenant(
                    phone: phoneNumber,
                    tenantId: tenantId
                )
                
                if response.success {
                    // Show OTP input after successful registration request
                    DispatchQueue.main.async {
                        isLoading = false
                        showPhoneInput = false
                        showOTPInput = true
                        errorMessage = ""
                    }
                } else {
                    DispatchQueue.main.async {
                        isLoading = false
                        errorMessage = response.message.isEmpty ? "Registration failed" : response.message
                    }
                }
            } catch {
                DispatchQueue.main.async {
                    isLoading = false
                    errorMessage = error.localizedDescription
                }
            }
        }
    }
    
    private func verifyOTP() {
        isLoading = true
        errorMessage = ""
        
        Task {
            do {
                let tenantId = PreferencesManager.shared.getTenantId() ?? "restro_123"
                let response = try await TenantService.shared.verifyOTPAndRegister(
                    phone: phoneNumber,
                    tenantId: tenantId,
                    code: otpCode
                )
                
                if response.success {
                    // After OTP verification, login to get full tenant data and token
                    await loginAfterOTPVerification(tenantId: tenantId)
                } else {
                    DispatchQueue.main.async {
                        isLoading = false
                        errorMessage = response.message.isEmpty ? "OTP verification failed" : response.message
                    }
                }
            } catch {
                DispatchQueue.main.async {
                    isLoading = false
                    errorMessage = error.localizedDescription
                }
            }
        }
    }
    
    private func loginAfterOTPVerification(tenantId: String) async {
        do {
            let loginResponse = try await TenantService.shared.loginTenant(
                phone: phoneNumber,
                tenantId: tenantId
            )
            
            if loginResponse.success, let data = loginResponse.data {
                // Save full tenant login data
                PreferencesManager.shared.saveTenantLoginData(
                    tenantId: data.tenantId ?? tenantId,
                    token: data.token ?? "",
                    name: data.name ?? "",
                    email: data.email ?? "",
                    phone: data.phone ?? phoneNumber,
                    type: data.type ?? "",
                    plan: data.plan ?? "",
                    status: data.status ?? ""
                )
                
                // Show verified status
                DispatchQueue.main.async {
                    isLoading = false
                    showOTPInput = false
                    isVerified = true
                    errorMessage = ""
                }
            } else {
                DispatchQueue.main.async {
                    isLoading = false
                    errorMessage = loginResponse.message.isEmpty ? "Login failed" : loginResponse.message
                }
            }
        } catch {
            DispatchQueue.main.async {
                isLoading = false
                errorMessage = error.localizedDescription
            }
        }
    }
}

private struct DetailRow: View {
    let label: String
    let value: String
    let textSecondary: Color
    let textMuted: Color

    var body: some View {
        HStack(alignment: .top) {
            Text(label.uppercased())
                .font(.system(size: 11, weight: .medium))
                .foregroundColor(textMuted)
                .kerning(0.8)
                .frame(width: 72, alignment: .leading)
            Text(value)
                .font(.system(size: 14))
                .foregroundColor(textSecondary)
        }
    }
}
