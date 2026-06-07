package com.example.app11_geotracker;

// --- IMPORTS DES APIS ANDROID ---
import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.location.LocationProvider;
import android.os.Bundle;
import android.telephony.TelephonyManager;
import android.widget.TextView;
import android.widget.Toast;

// --- IMPORTS COMPATIBILITÉ ET VOLLEY (RESEAU) ---
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

// --- UTILITAIRES DE DATE ET COLLECTIONS ---
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Activité principale du TP - GeoTracker
 * Rôle : Récupérer les coordonnées GPS et les envoyer au script PHP en POST via Volley.
 */
public class MainActivity extends AppCompatActivity {

    private double latitude;
    private double longitude;
    private double altitude;
    private float accuracy;

    // Volley : File d'attente globale pour gérer l'envoi asynchrone des requêtes HTTP
    private RequestQueue requestQueue;

    // Composant UI pour afficher les coordonnées sur l'application
    private TextView tvInfo;

    // URL locale de notre serveur Apache (Wamp/XAMPP). /! IP machin.
    private String insertUrl = "http://192.168.1.11/localisation/createPosition.php";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main); // Liaison avec notre layout customisé (Dashboard)

        // Initialisation des composants UI et réseau
        tvInfo = findViewById(R.id.tvInfo);
        requestQueue = Volley.newRequestQueue(getApplicationContext());

        // Récupération du service système de localisation d'Android
        LocationManager locationManager =
                (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        // --- SÉCURITÉ ANDROID : Gestion des permissions au Runtime ---
        // Obligatoire depuis Android 6.0 pour les données sensibles (GPS, état téléphone)
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

            // Si on n'a pas les droits, on ouvre la pop-up système pour les demander
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,   // GPS Précis
                            Manifest.permission.ACCESS_COARSE_LOCATION, // Position Réseau/Wi-Fi
                            Manifest.permission.READ_PHONE_STATE        // Demandé par le sujet (historique IMEI)
                    }, 1);
            return; // On arrête l'exécution en attendant la réponse de l'utilisateur
        }

        // --- ÉCOUTE DES CHANGEMENTS GPS ---
        // Configuration demandée par le sujet : 60000 ms (1 min) et 150 mètres minimum d'écart
        locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                60000,
                150,
                new LocationListener() {

                    // Callback déclenché dès que le téléphone bouge de + de 150m (ou via simulation émulateur)
                    @Override
                    public void onLocationChanged(Location location) {
                        // Extraction des données du hardware GPS
                        latitude = location.getLatitude();
                        longitude = location.getLongitude();
                        altitude = location.getAltitude();
                        accuracy = location.getAccuracy();

                        // Formater la chaîne dynamiquement en utilisant strings.xml (bonne pratique internationalisation)
                        String msg = getString(R.string.new_location,
                                String.valueOf(latitude),
                                String.valueOf(longitude),
                                String.valueOf(altitude),
                                String.valueOf(accuracy));

                        // Mise à jour de l'UI et feedback visuel instantané
                        tvInfo.setText(msg);
                        Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_LONG).show();

                        // Déclenchement automatique de l'envoi HTTP vers notre backend PHP/MySQL
                        addPosition(latitude, longitude);
                    }

                    // Callback sur le changement d'état du capteur GPS (ex: Perte de signal en tunnel)
                    @Override
                    public void onStatusChanged(String provider, int status, Bundle extras) {
                        String newStatus = "";
                        switch (status) {
                            case LocationProvider.OUT_OF_SERVICE:
                                newStatus = "OUT_OF_SERVICE";
                                break;
                            case LocationProvider.TEMPORARILY_UNAVAILABLE:
                                newStatus = "TEMPORARILY_UNAVAILABLE";
                                break;
                            case LocationProvider.AVAILABLE:
                                newStatus = "AVAILABLE";
                                break;
                        }

                        String msgStatus = getString(R.string.provider_new_status, provider, newStatus);
                        Toast.makeText(getApplicationContext(), msgStatus, Toast.LENGTH_SHORT).show();
                    }

                    // Callback quand l'utilisateur active le GPS dans ses raccourcis Android
                    @Override
                    public void onProviderEnabled(String provider) {
                        String msg = getString(R.string.provider_enabled, provider);
                        Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
                    }

                    // Callback quand l'utilisateur coupe son GPS
                    @Override
                    public void onProviderDisabled(String provider) {
                        String msg = getString(R.string.provider_disabled, provider);
                        Toast.makeText(getApplicationContext(), msg, Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    /**
     * Envoie la position courante vers le serveur distant via Volley (méthode POST).
     */
    private void addPosition(final double lat, final double lon) {
        // Création d'une requête de type String (attend une réponse au format texte brut de PHP)
        StringRequest request = new StringRequest(
                Request.Method.POST, // Méthode HTTP utilisée
                insertUrl,           // Cible du script PHP
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Succès : On affiche la chaîne renvoyée par le script (ex: "Position enregistrée avec succès")
                        Toast.makeText(getApplicationContext(), response, Toast.LENGTH_SHORT).show();
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Échec : Problème réseau, mauvaise IP, serveur éteint ou pare-feu bloquant
                        Toast.makeText(getApplicationContext(), "Erreur lors de l'envoi", Toast.LENGTH_SHORT).show();
                    }
                }
        ) {
            // Surcharge de getParams() pour définir les données à envoyer dans le corps de la requête POST
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                HashMap<String, String> params = new HashMap<>();

                // Formatage de la date système au format standard MySQL (YYYY-MM-DD HH:MM:SS)
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

                // Emballage des données géographiques dans la Map (reçues via $_POST côté PHP)
                params.put("latitude", String.valueOf(lat));
                params.put("longitude", String.valueOf(lon));
                params.put("date_position", sdf.format(new Date()));

                // --- FIX SÉCURITÉ CONTOURLEMENT IMEI (Android 10+) ---
                // Le getDeviceId() classique plante sur les API récentes (READ_PRIVILEGED_PHONE_STATE requise).
                // Solution : On utilise l'ANDROID_ID qui est unique, stable, et ne requiert aucune permission invasive.
                String androidId = android.provider.Settings.Secure.getString(
                        getContentResolver(),
                        android.provider.Settings.Secure.ANDROID_ID
                );

                // On injecte l'identifiant sous la clé "imei" pour rester 100% transparent vis-à-vis du script PHP
                params.put("imei", androidId != null ? androidId : "unknown_device");

                return params;
            }
        };

        // Ajout final de la requête configurée dans la file d'attente de Volley pour exécution asynchrone
        requestQueue.add(request);
    }
}