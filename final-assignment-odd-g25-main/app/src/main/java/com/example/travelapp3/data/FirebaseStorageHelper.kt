import android.net.Uri
import com.google.firebase.storage.FirebaseStorage

object FirebaseStorageHelper {

    private val storage = FirebaseStorage.getInstance().reference

    /**
     * Uploads the image to Firebase Storage and returns a download URL.
     * @param imageUri: Uri of the image (from gallery, camera, etc.)
     * @param userId: ID to uniquely name the image
     * @param onSuccess: Callback with download URL as String
     * @param onFailure: Callback with Exception
     */
    fun uploadProfilePicture(
        imageUri: Uri,
        userId: String,
        onSuccess: (String) -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val fileRef = storage.child("pictures/$userId${System.currentTimeMillis()}.jpg")

        fileRef.putFile(imageUri)
            .addOnSuccessListener {
                fileRef.downloadUrl.addOnSuccessListener { uri ->
                    onSuccess(uri.toString())
                }.addOnFailureListener { onFailure(it) }
            }
            .addOnFailureListener { onFailure(it) }
    }
}
