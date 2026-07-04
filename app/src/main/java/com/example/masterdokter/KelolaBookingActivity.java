package com.example.masterdokter;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

public class KelolaBookingActivity extends AppCompatActivity {

    TextView tvSelectedBooking;
    Button btnDiproses, btnSelesai;
    ListView listBooking;

    ArrayList<String> displayList = new ArrayList<>();
    ArrayList<JSONObject> bookingList = new ArrayList<>();
    String selectedIdBooking = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_kelola_booking);

        tvSelectedBooking = findViewById(R.id.tvSelectedBooking);
        btnDiproses = findViewById(R.id.btnDiproses);
        btnSelesai = findViewById(R.id.btnSelesai);
        listBooking = findViewById(R.id.listBooking);

        listBooking.setOnItemClickListener((parent, view, position, id) -> {
            try {
                JSONObject obj = bookingList.get(position);
                selectedIdBooking = obj.getString("id_booking");
                tvSelectedBooking.setText("Booking ID: " + selectedIdBooking + " (" + obj.getString("nama_dokter") + ")");
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        btnDiproses.setOnClickListener(v -> updateStatus("Dalam pemeriksaan"));
        btnSelesai.setOnClickListener(v -> updateStatus("Selesai"));

        new LoadBookingTask().execute();
    }

    private void updateStatus(String status) {
        if (selectedIdBooking.equals("")) {
            Toast.makeText(this, "Pilih booking terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }
        new UpdateStatusTask().execute(selectedIdBooking, status);
    }

    class LoadBookingTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            try {
                URL url = new URL(Config.BASE_URL + "get_all_booking.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                return sb.toString();
            } catch (Exception e) {
                return "Error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String s) {
            try {
                displayList.clear();
                bookingList.clear();
                JSONObject json = new JSONObject(s);
                JSONArray arr = json.getJSONArray("booking");
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    bookingList.add(obj);
                    String info = "ID: " + obj.getString("id_booking") + 
                                 "\nDokter: " + obj.getString("nama_dokter") +
                                 "\nStatus: " + obj.getString("status") +
                                 "\nKeluhan: " + obj.getString("keluhan");
                    displayList.add(info);
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(KelolaBookingActivity.this, android.R.layout.simple_list_item_1, displayList);
                listBooking.setAdapter(adapter);
            } catch (Exception e) {
                Toast.makeText(KelolaBookingActivity.this, "Gagal memuat data: " + s, Toast.LENGTH_LONG).show();
            }
        }
    }

    class UpdateStatusTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... params) {
            try {
                String postData = "id_booking=" + URLEncoder.encode(params[0], "UTF-8") +
                                 "&status=" + URLEncoder.encode(params[1], "UTF-8");
                
                URL url = new URL(Config.BASE_URL + "update_status_booking.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setDoOutput(true);
                
                OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream());
                writer.write(postData);
                writer.flush();
                
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) sb.append(line);
                return sb.toString();
            } catch (Exception e) {
                return "Error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String s) {
            try {
                JSONObject obj = new JSONObject(s);
                Toast.makeText(KelolaBookingActivity.this, obj.getString("message"), Toast.LENGTH_SHORT).show();
                new LoadBookingTask().execute(); // Refresh list
            } catch (Exception e) {
                Toast.makeText(KelolaBookingActivity.this, s, Toast.LENGTH_LONG).show();
            }
        }
    }
}
