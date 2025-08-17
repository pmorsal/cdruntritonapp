package com.example.cdruntriton.ui.auth

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.compose.material3.SnackbarHostState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cdruntriton.models.Socio
import javax.mail.Session
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Properties
import javax.mail.Authenticator
import javax.mail.Message
import javax.mail.MessagingException
import javax.mail.PasswordAuthentication
import javax.mail.Transport
import java.net.URLDecoder
import com.google.firebase.ktx.Firebase
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.storage.ktx.storage
import com.google.firebase.firestore.FieldValue



class AuthViewModel : ViewModel() {

    // Instancias de Firestore y Firebase Storage
    private val firestore = FirebaseFirestore.getInstance()
    private val storage = FirebaseStorage.getInstance()

    // Estados principales del usuario
    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> get() = _isAdmin

    private val _socioId = MutableStateFlow<String?>(null)
    val socioId: StateFlow<String?> get() = _socioId

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> get() = _isLoading

    // Información del perfil del usuario
    private val _userName = MutableStateFlow("Usuario")
    val userName: StateFlow<String> get() = _userName

    private val _userEmail = MutableStateFlow("Sin correo")
    val userEmail: StateFlow<String> get() = _userEmail


    private val _photoPath = MutableStateFlow<String?>(null)
    val photoPath: StateFlow<String?> = _photoPath

    private val _profileImageVersion = MutableStateFlow(0)
    val profileImageVersion: StateFlow<Int> = _profileImageVersion

    private val _numeroSocio = MutableStateFlow("N/A")
    val numeroSocio: StateFlow<String> get() = _numeroSocio

    private val _userPhone = MutableStateFlow("Teléfono no disponible")
    val userPhone: StateFlow<String> get() = _userPhone

    private val _userBirthDate = MutableStateFlow("Fecha no disponible")
    val userBirthDate: StateFlow<String> get() = _userBirthDate

    private val _userApellido = MutableStateFlow("Apellido")
    val userApellido: StateFlow<String> get() = _userApellido

    private val _userDni = MutableStateFlow("DNI no disponible")
    val userDni: StateFlow<String> get() = _userDni

    private val _tipoFederacion = MutableStateFlow("No especificado")
    val tipoFederacion: StateFlow<String> get() = _tipoFederacion

    private val _modalidadFederacion = MutableStateFlow("No especificada")
    val modalidadFederacion: StateFlow<String> get() = _modalidadFederacion

    private val _categoriaFederacion = MutableStateFlow("No especificada")
    val categoriaFederacion: StateFlow<String> get() = _categoriaFederacion

    private val _numeroLicenciaFederativa = MutableStateFlow("No disponible")
    val numeroLicenciaFederativa: StateFlow<String> get() = _numeroLicenciaFederativa


    // Variable para evitar recargas innecesarias de datos del usuario
    private var currentSocioId: String? = null




    // Inicializa los datos del usuario observando el socioId
    init {
        // Configura valores predeterminados
        _isAdmin.value = false // Por defecto, no es administrador
    }



    /**
     * Inicializa el estado del usuario desde SharedPreferences.
     */
    suspend fun initUserState(context: Context) {
        val sharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        val socioId = sharedPreferences.getString("socioId", null) // Recupera el socioId
        val isAdmin = sharedPreferences.getBoolean("isAdmin", false) // Recupera el estado de administrador

        if (socioId != null) {
            _socioId.value = socioId
            _isAdmin.value = isAdmin
            loadUserData(socioId) // Carga datos adicionales del usuario
        } else {
            _socioId.value = null // Si no hay socioId, restablece el estado
        }
    }

    /**
     * Carga el estado de administrador desde SharedPreferences.
     */
    fun loadIsAdminFromPreferences(context: Context) {
        val sharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        val isAdmin = sharedPreferences.getBoolean("isAdmin", false)
        _isAdmin.value = isAdmin
    }

    /**
     * Carga los datos del usuario desde Firestore.
     */
    suspend fun loadUserData(socioId: String) {
        if (socioId == currentSocioId) return
        currentSocioId = socioId

        try {
            _isLoading.value = true

            val doc = firestore.collection("socios").document(socioId).get().await()

            // Campos de perfil (sin defaults artificiales)
            _userName.value  = doc.getString("nombre").orEmpty()
            _userApellido.value = doc.getString("apellidos").orEmpty()
            _userEmail.value = doc.getString("email").orEmpty()
            _numeroSocio.value = doc.getLong("numeroSocio")?.toString().orEmpty()
            _userPhone.value = doc.getString("telefono").orEmpty()
            _userBirthDate.value = doc.getString("fechaNacimiento").orEmpty()
            _userDni.value = doc.getString("dni").orEmpty()
            _isAdmin.value = doc.getBoolean("isAdmin") ?: false
            _tipoFederacion.value = doc.getString("tipoFederacion").orEmpty()
            _modalidadFederacion.value = doc.getString("modalidadFederacion").orEmpty()
            _categoriaFederacion.value = doc.getString("categoriaFederacion").orEmpty()
            _numeroLicenciaFederativa.value = doc.getString("numeroLicenciaFederativa").orEmpty()

            // ---- Nueva gestión de imagen ----
            val pathFromDoc = doc.getString("photoPath")
            val versionFromDoc = (doc.getLong("profileImageVersion") ?: 0L).toInt()

            if (!pathFromDoc.isNullOrBlank()) {
                _photoPath.value = pathFromDoc
                _profileImageVersion.value = versionFromDoc
            } else {
                // Compat: documentos antiguos con "photoUrl"
                val legacyUrl = doc.getString("photoUrl")
                if (!legacyUrl.isNullOrBlank() && legacyUrl.contains("/o/")) {
                    val extracted = legacyUrl
                        .substringAfter("/o/")
                        .substringBefore("?")
                        .let { URLDecoder.decode(it, "UTF-8") }

                    _photoPath.value = extracted
                    _profileImageVersion.value = if (extracted.isNotBlank()) 1 else 0
                } else {
                    _photoPath.value = null
                    _profileImageVersion.value = 0
                }
            }


        } catch (e: Exception) {
            Log.e("AuthViewModel", "Error al cargar datos del usuario: ${e.message}", e)
        } finally {
            _isLoading.value = false
        }
    }


    /**
     * Verifica si el usuario está autenticado comprobando la existencia de un socioId.
     */
    fun isUserAuthenticated(context: Context): Boolean {
        val sharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        return sharedPreferences.getString("socioId", null) != null
    }

    /**
     * Envía un código único al usuario tras verificar su existencia.
     */
    suspend fun checkIfUserExistsAndSendCode(input: String, context: Context): Boolean {
        return try {
            Log.d("Firestore", "Iniciando verificación de usuario para: $input")

            val userSnapshot = if (input.contains("@")) {
                firestore.collection("socios").whereEqualTo("email", input).get().await()
            } else {
                firestore.collection("socios").whereEqualTo("telefono", input).get().await()
            }

            if (userSnapshot.documents.isNotEmpty()) {
                val userDoc = userSnapshot.documents[0]

                // Crear un objeto Socio con los datos del documento
                val socio = userDoc.toObject(Socio::class.java)!!.copy(id = userDoc.id)

                val uniqueCode = generateUniqueCode()

                // Actualizar Firestore con la clave única
                firestore.collection("socios").document(socio.id!!)
                    .update("claveUnica", uniqueCode, "timestamp", System.currentTimeMillis()).await()

                // Enviar el código al correo
                sendEmailWithCode(context, socio, uniqueCode)

                Log.d("Firestore", "Código enviado a: ${socio.email}")
                Toast.makeText(context, "Usuario encontrado, código enviado", Toast.LENGTH_LONG).show()
                true
            } else {
                Log.d("Firestore", "Usuario no encontrado: $input")
                Toast.makeText(context, "Usuario no encontrado", Toast.LENGTH_LONG).show()
                false
            }
        } catch (e: Exception) {
            Log.e("Firestore", "Error al verificar usuario: ${e.message}", e)
            Toast.makeText(context, "Error al verificar usuario: ${e.message}", Toast.LENGTH_LONG).show()
            false
        }
    }





    /**
     * Verifica el código ingresado por el usuario.
     */
    suspend fun verifyCode(
        input: String,
        enteredCode: String,
        context: Context,
        snackbarHostState: SnackbarHostState,
        onSuccess: () -> Unit
    ): Boolean {
        _isLoading.value = true
        return try {
            // Buscar al usuario por email o teléfono
            val userSnapshot = if (input.contains("@")) {
                firestore.collection("socios").whereEqualTo("email", input).get().await()
            } else {
                firestore.collection("socios").whereEqualTo("telefono", input).get().await()
            }

            if (userSnapshot.documents.isNotEmpty()) {
                val userDoc = userSnapshot.documents[0]
                val storedCode = userDoc.getString("claveUnica")
                val timestamp = userDoc.getLong("timestamp") ?: 0L

                // Validar el código y su expiración
                if (storedCode == enteredCode && System.currentTimeMillis() - timestamp < 600000) {
                    val socioId = userDoc.id
                    val isAdminValue = userDoc.getBoolean("isAdmin") ?: false
                    Log.d("AuthViewModel", "Asignando socioId = $socioId")

                    // Guardar estado en SharedPreferences
                    storeUserState(context, socioId, isAdminValue)

                    // Actualizar estados en el ViewModel
                    _socioId.value = socioId
                    _isAdmin.value = isAdminValue

                    // Sincronizar el socioId para evitar errores de navegación
                    setSocioId(context)

                    // Limpia el código único en Firestore
                    firestore.collection("socios").document(socioId)
                        .update(
                            mapOf(
                                "estadoVerificado" to true,
                                "claveUnica" to "",
                                "timestamp" to null
                            )
                        ).await()

                    // Notificar al usuario del éxito
                    snackbarHostState.showSnackbar("Código verificado correctamente.")
                    onSuccess()
                    true
                } else {
                    // Manejar código incorrecto o expirado
                    snackbarHostState.showSnackbar("Código incorrecto o expirado.")
                    false
                }
            } else {
                // Manejar usuario no encontrado
                snackbarHostState.showSnackbar("Usuario no encontrado.")
                false
            }
        } catch (e: Exception) {
            // Manejar errores de red o de Firestore
            Log.e("AuthViewModel", "Error al verificar código: ${e.message}")
            snackbarHostState.showSnackbar("Error al verificar código.")
            false
        } finally {
            // Asegurar que el estado de carga se actualice
            _isLoading.value = false
        }
    }


    /**
     * Actualiza el socioId desde SharedPreferences y sincroniza el estado.
     */
    private fun setSocioId(context: Context) {
        val sharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        val socioId = sharedPreferences.getString("socioId", null)
        if (!socioId.isNullOrEmpty()) {
            _socioId.value = socioId
        } else {
            Log.e("AuthViewModel", "Error: El socioId no está disponible en SharedPreferences")
        }
    }





    /**
     * Genera un código único de 6 dígitos.
     */
    private fun generateUniqueCode(): String {
        return (100000..999999).random().toString()
    }

    /**
     * Envío del código al usuario.
     */
    private fun sendEmailWithCode(context: Context, socio: Socio, code: String) {
        val username = "club@runtriton.com" // Tu correo
        val password = "Ut8Jek2mgCDTc-c" // La contraseña de tu cuenta en cPanel

        val props = Properties().apply {
            put("mail.smtp.host", "mail.runtriton.com")
            put("mail.smtp.socketFactory.port", "465")
            put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory")
            put("mail.smtp.auth", "true")
            put("mail.smtp.port", "465")
        }

        // Usa coroutines para operaciones de red
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val session = Session.getInstance(props, object : Authenticator() {
                    override fun getPasswordAuthentication(): PasswordAuthentication {
                        return PasswordAuthentication(username, password)
                    }
                })

                val message = MimeMessage(session).apply {
                    setFrom(InternetAddress(username))
                    addRecipient(Message.RecipientType.TO, InternetAddress(socio.email))
                    subject = "Tu código de autenticación"
                    setText(
                        """
                    Hola ${socio.nombre},

                    Tu código de autenticación es: $code

                    Este código es válido durante los próximos 10 minutos.

                    Gracias,
                    Equipo del Club Runtriton
                    """.trimIndent()
                    )
                }

                // Enviar el correo
                Transport.send(message)

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Correo enviado a ${socio.email}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: MessagingException) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Error al enviar correo: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }




    /**
     * Guarda el estado del usuario en SharedPreferences.
     */
    private fun storeUserState(context: Context, socioId: String, isAdmin: Boolean) {
        val sharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putString("socioId", socioId)
            putBoolean("isAdmin", isAdmin)
            apply()
        }
    }
    /**
     * Sube una imagen de perfil del usuario a Firebase Storage.
     */

    fun uploadProfilePhoto(
        socioId: String,
        photoUri: Uri,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val storage = Firebase.storage
        val db = Firebase.firestore

        val path = "profile_pictures/$socioId.jpg"
        val photoRef = storage.reference.child(path)

        // 1) Subir el archivo
        photoRef.putFile(photoUri)
            .addOnSuccessListener {
                // 2) Actualizar Firestore en transacción (path + versión++)
                val docRef = db.collection("socios").document(socioId)
                db.runTransaction { tx ->
                    val snap = tx.get(docRef)
                    val current = (snap.getLong("profileImageVersion") ?: 0L).toInt()
                    val next = current + 1
                    tx.update(docRef, mapOf(
                        "photoPath" to path,
                        "profileImageVersion" to next,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ))
                    // devolver valores para refrescar estado local
                    next
                }.addOnSuccessListener { next ->
                    _photoPath.value = path
                    _profileImageVersion.value = next
                    onSuccess()
                }.addOnFailureListener { e ->
                    onError(e.message ?: "Error guardando metadatos")
                }
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Error subiendo imagen")
            }
    }

    fun updateProfileData(
        socioId: String,
        newData: Map<String, Any>,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                firestore.collection("socios").document(socioId).update(newData).await()
                // Actualiza los valores locales si la operación es exitosa
                newData["nombre"]?.let { _userName.value = it as String }
                newData["email"]?.let { _userEmail.value = it as String }
                newData["apellidos"]?.let { _userApellido.value = it as String }
                newData["telefono"]?.let { _userPhone.value = it as String }
                newData["fechaNacimiento"]?.let { _userBirthDate.value = it as String }
                newData["dni"]?.let { _userDni.value = it as String }
                onSuccess()
            } catch (e: Exception) {
                onError(e.message ?: "Error desconocido")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun sendContactEmail(
        context: Context,
        name: String,
        email: String,  // Correo del usuario
        message: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val username = "club@runtriton.com"
        val password = "Ut8Jek2mgCDTc-c"

        val props = Properties().apply {
            put("mail.smtp.host", "mail.runtriton.com")
            put("mail.smtp.socketFactory.port", "465")
            put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory")
            put("mail.smtp.auth", "true")
            put("mail.smtp.port", "465")
        }

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val session = Session.getInstance(props, object : Authenticator() {
                    override fun getPasswordAuthentication(): PasswordAuthentication {
                        return PasswordAuthentication(username, password)
                    }
                })

                // 1) Correo al CLUB
                val adminMessage = MimeMessage(session).apply {
                    setFrom(InternetAddress(username))
                    addRecipient(Message.RecipientType.TO, InternetAddress("club@runtriton.com"))
                    subject = "Nueva incidencia de $name"
                    setText(
                        """
                    Nueva consulta desde el formulario de contacto:

                    Nombre: $name
                    Email: $email
                    Mensaje:
                    $message

                    Revisa y responde a este correo para atender la solicitud.
                    """.trimIndent()
                    )
                }
                Transport.send(adminMessage)

                // 2) Respuesta automática al USUARIO
                val userMessage = MimeMessage(session).apply {
                    setFrom(InternetAddress(username))
                    addRecipient(Message.RecipientType.TO, InternetAddress(email))
                    subject = "¡Gracias por contactarnos, $name! – C.D. Runtritón Cartagena"
                    setText(
                        """
                    ¡Hola $name! 👋
                            
                            Hemos recibido tu mensaje y pronto nos pondremos en contacto contigo.

                            🔹 Si tu consulta es sobre inscripciones o entrenamientos, puedes revisar nuestra app oficial o nuestra web para más información.
                            🔹 Si necesitas asistencia con eventos o competiciones, responderemos lo antes posible.
                            🔹 Para temas administrativos o federativos, te daremos una respuesta en un plazo máximo de 48 horas.

                            Gracias por ser parte de la comunidad Runtritón 🏃‍♂️🔥
                            ¡Nos vemos en la línea de salida!

                            C.D. Runtritón Cartagena
                            📍 Cartagena, España
                        """.trimIndent()
                    )
                }
                Transport.send(userMessage)

                withContext(Dispatchers.Main) {
                    onSuccess()
                }
            } catch (e: MessagingException) {
                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Error desconocido")
                }
            }
        }
    }





    /**
     * Cierra la sesión y restablece los datos locales.
     */
    fun logoutUser(context: Context) {
        val sharedPreferences = context.getSharedPreferences("auth_prefs", Context.MODE_PRIVATE)
        sharedPreferences.edit().clear().apply() // Limpia los datos almacenados.
        _isAdmin.value = false
        _socioId.value = null
    }
}









