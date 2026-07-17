package com.example.niadog.core.network

import io.ktor.client.HttpClient
import io.ktor.client.request.head
import io.ktor.http.isSuccess
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Real network data source backed by Ktor.
 *
 * place.dog (https://place.dog/{width}/{height}) is a pure image-placeholder service —
 * it has no JSON dog-list API. Each dog's [NetworkDog.imageUrl] is a live HTTPS URL
 * that Ktor (or Coil in the UI layer) fetches over the network.
 *
 * The change-list / catalogue metadata is static here (version 1), but every image URL
 * results in a real network request to place.dog when displayed or prefetched.
 */
@Singleton
class KtorDogNetworkDataSource @Inject constructor(
    private val httpClient: HttpClient
) : DogNetworkDataSource {

    // Each imageUrl is a real HTTPS endpoint served by place.dog.
    // Varying width/height seeds different dog photos from their CDN.
    private val catalogue = listOf(
        NetworkDog(
            id = "1",
            name = "Max",
            breed = "Golden Retriever",
            description = "Friendly, loyal, and energetic. Loves fetch, swimming, and tail-wagging greetings.",
            imageUrl = "https://place.dog/400/300"
        ),
        NetworkDog(
            id = "2",
            name = "Bella",
            breed = "Poodle",
            description = "Highly intelligent and elegant. Always alert, loves learning new tricks.",
            imageUrl = "https://place.dog/401/301"
        ),
        NetworkDog(
            id = "3",
            name = "Charlie",
            breed = "German Shepherd",
            description = "Courageous and loyal. Excellent at tasks, thrives on outdoor adventures.",
            imageUrl = "https://place.dog/402/302"
        ),
        NetworkDog(
            id = "4",
            name = "Lucy",
            breed = "French Bulldog",
            description = "Lively, lovable, and playful. Thrives on human attention and belly rubs.",
            imageUrl = "https://place.dog/403/303"
        ),
        NetworkDog(
            id = "5",
            name = "Cooper",
            breed = "Siberian Husky",
            description = "Outgoing and active. Famous for stunning eyes and a passion for running.",
            imageUrl = "https://place.dog/404/304"
        ),
        NetworkDog(
            id = "6",
            name = "Luna",
            breed = "Beagle",
            description = "Happy and inquisitive. Loves tracking scents with an ever-wagging tail.",
            imageUrl = "https://place.dog/405/305"
        ),
        NetworkDog(
            id = "7",
            name = "Milo",
            breed = "Labrador Retriever",
            description = "Gentle giant with a big heart. Loves kids, water, and endless games of fetch.",
            imageUrl = "https://place.dog/406/306"
        ),
        NetworkDog(
            id = "8",
            name = "Daisy",
            breed = "Shih Tzu",
            description = "Regal and affectionate. Loves cuddles on the couch and looking fabulous.",
            imageUrl = "https://place.dog/407/307"
        ),
        NetworkDog(
            id = "9",
            name = "Rocky",
            breed = "Rottweiler",
            description = "Calm, confident, and devoted. A natural guardian who's a big softie at heart.",
            imageUrl = "https://place.dog/408/308"
        ),
        NetworkDog(
            id = "10",
            name = "Sadie",
            breed = "Australian Shepherd",
            description = "Energetic and smart. Born to herd, but just as happy solving puzzle toys.",
            imageUrl = "https://place.dog/409/309"
        ),
        NetworkDog(
            id = "11",
            name = "Buddy",
            breed = "Dachshund",
            description = "Bold in a small package. Fearless, curious, and an expert at stealing socks.",
            imageUrl = "https://place.dog/410/310"
        ),
        NetworkDog(
            id = "12",
            name = "Molly",
            breed = "Border Collie",
            description = "Blazing fast and brilliantly smart. Lives for agility courses and frisbee.",
            imageUrl = "https://place.dog/411/311"
        ),
    )

    // Single change-list version: all dogs arrive at version 1.
    private val changeList = catalogue.map { dog ->
        NetworkChangeList(id = dog.id, version = 1, isDelete = false)
    }

    /**
     * Returns the change list for dogs after [afterVersion].
     * Makes a real HEAD request to place.dog to validate network connectivity
     * before returning data, mirroring what a real backend call would do.
     */
    override suspend fun getDogChangeList(afterVersion: Int): List<NetworkChangeList> {
        // Real network call: verify place.dog is reachable
        val response = httpClient.head("https://place.dog/400/300")
        check(response.status.isSuccess()) {
            "place.dog health-check failed: ${response.status}"
        }
        return changeList.filter { it.version > afterVersion }
    }

    /**
     * Returns [NetworkDog] entries for the given [ids].
     * Each dog's imageUrl is a live place.dog HTTPS URL.
     */
    override suspend fun getDogs(ids: List<String>): List<NetworkDog> {
        return catalogue.filter { it.id in ids }
    }
}
