// Archivo: functions/index.js

const functions = require("firebase-functions"); // Usamos la API v1
const admin = require("firebase-admin");
const logger = require("firebase-functions/logger");
const fs = require("fs");
const path = require("path");

// Inicializar Firebase Admin
admin.initializeApp();
const db = admin.firestore();

// -------------------------------------------------
// Función para importar socios (ya existente)
// -------------------------------------------------

// Ruta del archivo JSON
const filePath = path.join(__dirname, "socios_2025.json");

// Leer el archivo JSON
let socios;
try {
  const fileData = fs.readFileSync(filePath, "utf-8");
  socios = JSON.parse(fileData);
  logger.info("✅ Archivo JSON cargado correctamente.");
} catch (error) {
  logger.error("❌ Error al leer el archivo JSON:", error);
}

// Función HTTPS para importar socios
exports.importSocios = functions.https.onRequest(async (req, res) => {
  try {
    if (!socios || socios.length === 0) {
      throw new Error("El archivo JSON está vacío o no se cargó correctamente.");
    }

    const batch = db.batch();

    socios.forEach((socio) => {
      if (!socio.id || typeof socio.id !== "string" || socio.id.trim() === "") {
        logger.warn(`⚠️ Socio sin ID válido: ${JSON.stringify(socio)}`);
        return; // Saltar este registro
      }

      const docRef = db.collection("socios").doc(socio.id.trim());
      batch.set(docRef, socio);
    });

    await batch.commit();
    logger.info("✅ Datos importados correctamente a Firestore.");
    res.status(200).send("✅ Datos importados correctamente a Firestore.");
  } catch (error) {
    logger.error("❌ Error importando datos:", error);
    res.status(500).send(`❌ Error importando datos: ${error.message}`);
  }
});

// -------------------------------------------------
// Función programada para eliminar eventos caducados
// -------------------------------------------------

exports.eliminarEventosCaducados = functions.pubsub
  .schedule("0 0 * * *") // Se ejecuta a medianoche todos los días
  .onRun(async (context) => {
    const now = admin.firestore.Timestamp.now();
    const eventosRef = db.collection("eventos");

    try {
      // Buscar eventos cuya fechaEliminacion sea menor o igual al momento actual
      const snapshot = await eventosRef.where("fechaEliminacion", "<=", now).get();

      if (snapshot.empty) {
        logger.info("No hay eventos caducados para eliminar.");
        return null;
      }

      const batch = db.batch();
      snapshot.forEach((doc) => {
        logger.info(`Eliminando evento: ${doc.id}`);
        batch.delete(doc.ref);
      });

      await batch.commit();
      logger.info("Eventos caducados eliminados correctamente.");
    } catch (error) {
      logger.error("Error al eliminar eventos caducados:", error);
    }

    return null;
  });






