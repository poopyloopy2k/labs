package com.shvarsman.lastfmapp

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

data class TopTracksResponse(val toptracks: TopTracksData)
data class TopTracksData(val track: List<Track>)
data class Track(
    val name: String,
    val playcount: String,
    val listeners: String,
    val mbid: String?,
    val artist: Artist
)
data class Artist(val name: String)

interface LastFmApiService {
    @GET("?method=artist.gettoptracks&format=json&limit=10")
    suspend fun getTopTracks(
        @Query("artist") artistName: String,
        @Query("api_key") apiKey: String
    ): TopTracksResponse
}


object RetrofitClient {
    private const val BASE_URL = "https://ws.audioscrobbler.com/2.0/"

    val api: LastFmApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(LastFmApiService::class.java)
    }
}
