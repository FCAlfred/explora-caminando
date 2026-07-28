package com.example.exploracaminando.data.local.db

import androidx.room.TypeConverter
import com.example.exploracaminando.domain.model.PointOfInterest
import com.example.exploracaminando.domain.model.TrackingPoint
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromTrackingPoints(points: List<TrackingPoint>): String = gson.toJson(points)

    @TypeConverter
    fun toTrackingPoints(json: String): List<TrackingPoint> {
        val type = object : TypeToken<List<TrackingPoint>>() {}.type
        return gson.fromJson(json, type)
    }

    @TypeConverter
    fun fromPointsOfInterest(pois: List<PointOfInterest>): String = gson.toJson(pois)

    @TypeConverter
    fun toPointsOfInterest(json: String): List<PointOfInterest> {
        val type = object : TypeToken<List<PointOfInterest>>() {}.type
        return gson.fromJson(json, type)
    }
}
