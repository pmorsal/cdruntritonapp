package com.example.cdruntriton.ui.admin.tienda

import android.net.Uri
import androidx.lifecycle.ViewModel
import com.example.cdruntriton.models.Producto
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// ViewModel para la gestión de productos en la sección de la tienda
class AdminTiendaViewModel : ViewModel() {

    // Referencias a Firestore y Firebase Storage
    private val db = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // Estado para almacenar la lista de productos
    private val _productos = MutableStateFlow<List<Producto>>(emptyList())
    val productos: StateFlow<List<Producto>> get() = _productos

    // Estado para mostrar mensajes en el Snackbar
    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> get() = _snackbarMessage



    /**
     * Cargar productos desde Firestore en tiempo real
     */
    fun cargarProductos() {
        db.collection("productos")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    println("Error al cargar productos: ${error.message}")
                    return@addSnapshotListener
                }

                val productosList = snapshot?.documents?.mapNotNull { doc ->
                    val producto = doc.toObject(Producto::class.java)?.copy(id = doc.id)
                    println("Producto cargado: $producto") // 🔍 Debugging
                    producto
                } ?: emptyList()

                _productos.value = productosList
                println("Total productos cargados: ${productosList.size}") // 🔍 Debugging
            }
    }



    /**
     * Método para editar un producto
     */
    fun editarProducto(
        productoId: String,
        nuevosDatos: Producto,
        imageUri: Uri?,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        if (imageUri != null && !imageUri.toString().startsWith("https://")) {
            // Si el URI es local, subimos la nueva imagen al almacenamiento
            val storageRef = storage.reference.child("product_images/${imageUri.lastPathSegment}")
            val uploadTask = storageRef.putFile(imageUri)

            uploadTask.addOnSuccessListener {
                storageRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                    // Actualizamos los datos del producto con la URL de la imagen
                    val updatedProducto = nuevosDatos.copy(imageUrl = downloadUrl.toString())
                    db.collection("productos").document(productoId)
                        .set(updatedProducto)
                        .addOnSuccessListener { onSuccess() }
                        .addOnFailureListener { error ->
                            onError(error.message ?: "Error desconocido")
                        }
                }
            }.addOnFailureListener {
                onError(it.message ?: "Error al subir la imagen")
            }
        } else {
            // Si la imagen ya está en Firebase Storage, solo actualizamos los datos del producto
            db.collection("productos").document(productoId)
                .set(nuevosDatos)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { error ->
                    onError(error.message ?: "Error desconocido")
                }
        }
    }

    /**
     * Método para eliminar un producto
     */
    fun eliminarProducto(
        productoId: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        db.collection("productos").document(productoId)
            .delete()
            .addOnSuccessListener {
                // Actualizar la lista local de productos después de la eliminación
                _productos.value = _productos.value.filterNot { it.id == productoId }
                _snackbarMessage.value = "Producto eliminado correctamente."
                onSuccess()
            }
            .addOnFailureListener { error ->
                _snackbarMessage.value = "Error al eliminar el producto: ${error.message}"
                onError(error.message ?: "Error desconocido")
            }
    }

    /**
     * Crear un producto con una imagen asociada
     */
    fun crearProductoConImagen(
        nombre: String,
        descripcion: String,
        precio: Double,
        imageUri: Uri,
        tallas: List<String>,
        stock: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val storageRef = storage.reference.child("product_images/${imageUri.lastPathSegment}")
        val uploadTask = storageRef.putFile(imageUri)

        uploadTask.addOnSuccessListener {
            storageRef.downloadUrl.addOnSuccessListener { downloadUrl ->
                // Crear un mapa con los datos del producto
                val productoData = hashMapOf(
                    "nombre" to nombre,
                    "descripcion" to descripcion,
                    "precio" to precio,
                    "imageUrl" to downloadUrl.toString(),
                    "stock" to stock,
                    "tallas" to tallas
                )

                // Guardar los datos del producto en Firestore
                db.collection("productos")
                    .add(productoData)
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { exception ->
                        onError("Error al guardar el producto: ${exception.message}")
                    }
            }
        }.addOnFailureListener {
            onError("Error al subir la imagen: ${it.message}")
        }
    }

    /**
     * Obtener un producto específico por su ID
     */
    fun getProductoById(
        productoId: String,
        onSuccess: (Producto) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("productos").document(productoId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    try {
                        // Construir el producto a partir de los datos obtenidos
                        val producto = Producto(
                            id = doc.id,
                            nombre = doc.getString("nombre") ?: "",
                            descripcion = doc.getString("descripcion") ?: "",
                            precio = doc.getDouble("precio") ?: 0.0,
                            imageUrl = doc.getString("imageUrl") ?: "",
                            imagenRes = doc.getString("imagenRes") ?: "",
                            stock = (doc.getLong("stock") ?: 0).toInt(),
                            tallas = (doc.get("tallas") as? List<String>) ?: emptyList()
                        )
                        onSuccess(producto)
                    } catch (e: Exception) {
                        onError("Error al procesar los datos del producto: ${e.message}")
                    }
                } else {
                    onError("El producto con ID $productoId no existe en la base de datos.")
                }
            }
            .addOnFailureListener { error ->
                onError("Error al obtener el producto: ${error.message ?: "Error desconocido"}")
            }
    }

    /**
     * Función para resetear el mensaje del Snackbar
     */
    fun resetSnackbarMessage() {
        _snackbarMessage.value = null
    }
}



