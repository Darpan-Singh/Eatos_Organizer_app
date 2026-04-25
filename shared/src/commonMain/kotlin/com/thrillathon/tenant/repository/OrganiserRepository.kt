package com.thrillathon.tenant.repository

import com.thrillathon.tenant.model.Organiser

class OrganiserRepository {
    fun getOrganiser(): Organiser = Organiser(
        tenantId = "tenant-example",
        name = "Example Restaurant",
        email = "contact@example.com",
        phone = "+1-555-0123",
        type = "restaurant",
        plan = "basic",
        status = "active"
    )
}
