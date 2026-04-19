package com.thrillathon.client.repository

import com.thrillathon.client.model.Event
import com.thrillathon.client.model.Seating
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.*

class EventRepository(private val token: String) {
    
    private val client = HttpClient {
        install(ContentNegotiation) {
            json()
        }
    }
    
    private val BASE_URL = "https://backendmongo-tau.vercel.app"
    
    suspend fun getEvents(): List<Event> {
        return try {
            val url = "$BASE_URL/api/organizers/me/events"
            val responseText = client.get(url) {
                header("Authorization", "Bearer $token")
            }.body<String>()
            
            parseEventsResponse(responseText)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    private fun parseEventsResponse(json: String): List<Event> {
        return try {
            val jsonObject = Json.parseToJsonElement(json).jsonObject
            val eventsArray = jsonObject["events"]?.jsonArray 
                ?: jsonObject["data"]?.jsonObject?.get("events")?.jsonArray
                ?: return emptyList()
            
            eventsArray.map { eventJson ->
                val obj = eventJson.jsonObject
                
                val seatings = obj["seatings"]?.jsonArray?.map { seatingJson ->
                    val sObj = seatingJson.jsonObject
                    Seating(
                        seatType = sObj["seatType"]?.jsonPrimitive?.content ?: "",
                        price = sObj["price"]?.jsonPrimitive?.double ?: 0.0,
                        totalSeats = sObj["totalSeats"]?.jsonPrimitive?.int ?: 0,
                        lockedSeats = sObj["lockedSeats"]?.jsonPrimitive?.int ?: 0,
                        seatsSold = sObj["seatsSold"]?.jsonPrimitive?.int ?: 0,
                        isActive = sObj["isActive"]?.jsonPrimitive?.boolean ?: true
                    )
                } ?: emptyList()

                Event(
                    id = obj["id"]?.jsonPrimitive?.content ?: obj["_id"]?.jsonPrimitive?.content ?: "",
                    eventName = obj["name"]?.jsonPrimitive?.content ?: "",
                    date = formatDate(obj["date"]?.jsonPrimitive?.content ?: ""),
                    status = obj["status"]?.jsonPrimitive?.content ?: "",
                    description = obj["description"]?.jsonPrimitive?.content ?: "",
                    location = obj["location"]?.jsonPrimitive?.content ?: "",
                    seatings = seatings
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
    
    private fun formatDate(dateStr: String): String {
        return try {
            // Parse ISO date and format it
            dateStr.split("T")[0]
        } catch (e: Exception) {
            dateStr
        }
    }
}
