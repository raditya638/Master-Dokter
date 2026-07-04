package com.example.masterdokter;

import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.masterdokter.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText etIdDokter, etNamaDokter, etSpesialis, etPoli, etHari, etJamPraktek;
    Button btnSimpan, btnUbah, btnHapus, btnKelolaBooking;
    ListView listDokter;

    ArrayList<String> dataList = new ArrayList<>();
    ArrayList<String> idList = new ArrayList<>();
    ArrayList<JSONObject> objectList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        etIdDokter = findViewById(R.id.etIdDokter);
        etNamaDokter = findViewById(R.id.etNamaDokter);
        etSpesialis = findViewById(R.id.etSpesialis);
        etPoli = findViewById(R.id.etPoli);
        etHari = findViewById(R.id.etHari);
        etJamPraktek = findViewById(R.id.etJamPraktek);

        btnSimpan = findViewById(R.id.btnSimpan);
        btnUbah = findViewById(R.id.btnUbah);
        btnHapus = findViewById(R.id.btnHapus);
        btnKelolaBooking = findViewById(R.id.btnKelolaBooking);

        listDokter = findViewById(R.id.listDokter);

        btnKelolaBooking.setOnClickListener(v -> {
            android.content.Intent i = new android.content.Intent(this, KelolaBookingActivity.class);
            startActivity(i);
        });

        btnSimpan.setOnClickListener(v -> {
            if (etNamaDokter.getText().toString().equals("")) {
                Toast.makeText(this, "Nama dokter harus diisi", Toast.LENGTH_SHORT).show();
            } else {
                new SimpanTask().execute(
                        etNamaDokter.getText().toString(),
                        etSpesialis.getText().toString(),
                        etPoli.getText().toString(),
                        etHari.getText().toString(),
                        etJamPraktek.getText().toString()
                );
            }
        });

        btnUbah.setOnClickListener(v -> {
            if (etIdDokter.getText().toString().equals("")) {
                Toast.makeText(this, "Pilih data dokter dulu", Toast.LENGTH_SHORT).show();
            } else {
                new UbahTask().execute(
                        etIdDokter.getText().toString(),
                        etNamaDokter.getText().toString(),
                        etSpesialis.getText().toString(),
                        etPoli.getText().toString(),
                        etHari.getText().toString(),
                        etJamPraktek.getText().toString()
                );
            }
        });

        btnHapus.setOnClickListener(v -> {
            if (etIdDokter.getText().toString().equals("")) {
                Toast.makeText(this, "Pilih data dokter dulu", Toast.LENGTH_SHORT).show();
            } else {
                new HapusTask().execute(etIdDokter.getText().toString());
            }
        });

        listDokter.setOnItemClickListener((parent, view, position, id) -> {
            try {
                JSONObject obj = objectList.get(position);

                etIdDokter.setText(obj.getString("id_dokter"));
                etNamaDokter.setText(obj.getString("nama_dokter"));
                etSpesialis.setText(obj.getString("spesialis"));
                etPoli.setText(obj.getString("poli"));
                etHari.setText(obj.getString("hari"));
                etJamPraktek.setText(obj.getString("jam_praktek"));

            } catch (Exception e) {
                Toast.makeText(this, "Gagal memilih data", Toast.LENGTH_SHORT).show();
            }
        });

        new TampilTask().execute();
    }

    class SimpanTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... d) {
            return kirimData("insert_dokter.php",
                    "nama_dokter=" + encode(d[0]) +
                            "&spesialis=" + encode(d[1]) +
                            "&poli=" + encode(d[2]) +
                            "&hari=" + encode(d[3]) +
                            "&jam_praktek=" + encode(d[4]));
        }

        @Override
        protected void onPostExecute(String hasil) {
            tampilPesan(hasil);
            kosongkan();
            new TampilTask().execute();
        }
    }

    class UbahTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... d) {
            return kirimData("update_dokter.php",
                    "id_dokter=" + encode(d[0]) +
                            "&nama_dokter=" + encode(d[1]) +
                            "&spesialis=" + encode(d[2]) +
                            "&poli=" + encode(d[3]) +
                            "&hari=" + encode(d[4]) +
                            "&jam_praktek=" + encode(d[5]));
        }

        @Override
        protected void onPostExecute(String hasil) {
            tampilPesan(hasil);
            kosongkan();
            new TampilTask().execute();
        }
    }

    class HapusTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... d) {
            return kirimData("delete_dokter.php",
                    "id_dokter=" + encode(d[0]));
        }

        @Override
        protected void onPostExecute(String hasil) {
            tampilPesan(hasil);
            kosongkan();
            new TampilTask().execute();
        }
    }

    class TampilTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... s) {
            try {
                URL url = new URL(com.example.masterdokter.Config.BASE_URL + "get_dokter.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream())
                );

                StringBuilder hasil = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    hasil.append(line);
                }

                return hasil.toString();

            } catch (Exception e) {
                return "Error: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String hasil) {
            try {
                dataList.clear();
                idList.clear();
                objectList.clear();

                JSONObject json = new JSONObject(hasil);
                JSONArray arr = json.getJSONArray("dokter");

                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    objectList.add(obj);

                    String isi =
                                    obj.getString("nama_dokter") + "\n" +
                                    obj.getString("spesialis") + "\n" +
                                    obj.getString("poli") + "\n" +
                                    obj.getString("hari") + ", " +
                                    obj.getString("jam_praktek");

                    dataList.add(isi);
                    idList.add(obj.getString("id_dokter"));
                }

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        MainActivity.this,
                        R.layout.list_item_dokter,
                        R.id.text_item,
                        dataList
                );

                listDokter.setAdapter(adapter);

            } catch (Exception e) {
                Toast.makeText(MainActivity.this, hasil, Toast.LENGTH_LONG).show();
            }
        }
    }

    private String kirimData(String filePhp, String postData) {
        try {
            URL url = new URL(com.example.masterdokter.Config.BASE_URL + filePhp);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();

            conn.setRequestMethod("POST");
            conn.setDoOutput(true);

            OutputStreamWriter writer = new OutputStreamWriter(conn.getOutputStream());
            writer.write(postData);
            writer.flush();

            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );

            StringBuilder hasil = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                hasil.append(line);
            }

            return hasil.toString();

        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    private String encode(String text) {
        try {
            return URLEncoder.encode(text, "UTF-8");
        } catch (Exception e) {
            return "";
        }
    }

    private void tampilPesan(String hasil) {
        try {
            JSONObject obj = new JSONObject(hasil);
            Toast.makeText(this, obj.getString("message"), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, hasil, Toast.LENGTH_LONG).show();
        }
    }

    private void kosongkan() {
        etIdDokter.setText("");
        etNamaDokter.setText("");
        etSpesialis.setText("");
        etPoli.setText("");
        etHari.setText("");
        etJamPraktek.setText("");
    }
}