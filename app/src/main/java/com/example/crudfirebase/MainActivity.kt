package com.example.crudfirebase

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.crudfirebase.databinding.ActivityMainBinding
import com.example.crudfirebase.model.data_mahasiswa
import com.firebase.ui.auth.AuthUI
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class MainActivity : AppCompatActivity(), View.OnClickListener {
    private var auth: FirebaseAuth? = null
    private val RC_SIGN_IN = 1
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Inisialisasi ID (Button) dan set onClickListener
        binding.logout.setOnClickListener(this)
        binding.save.setOnClickListener(this)
        binding.showdata.setOnClickListener(this)

        // Mendapatkan Instance Firebase Autentifikasi
        auth = FirebaseAuth.getInstance()
    }

    private fun isEmpty(s: String): Boolean {
        // Fungsi bantu untuk mengecek apakah string kosong
        return TextUtils.isEmpty(s)
    }

    override fun onClick(p0: View?) {
        when (p0?.id) {

            R.id.save -> {
                // FUNGSI CREATE DATA (SIMPAN)

                // Mendapatkan UserID dari pengguna yang Terautentikasi
                val getUserID = auth!!.currentUser!!.uid

                // Mendapatkan Instance dari Database
                val database = FirebaseDatabase.getInstance()

                // Menyimpan Data yang diinputkan User
                val getNIM: String = binding.nim.text.toString()
                val getNama: String = binding.nama.text.toString()
                val getJurusan: String = binding.jurusan.text.toString()
                val getJenisKelamin: String = binding.jenisKelamin.text.toString()
                val getAlamat: String = binding.alamat.text.toString()


                // Mendapatkan Referensi dari Database
                val getReference: DatabaseReference
                getReference = database.reference

                // Mengecek apakah ada data yang kosong
                if (isEmpty(getNIM) || isEmpty(getNama) || isEmpty(getJurusan) || isEmpty(getJenisKelamin) || isEmpty(getAlamat)) {
                    Toast.makeText(this@MainActivity, "Data tidak boleh ada yang kosong", Toast.LENGTH_SHORT).show()
                } else {
                    getReference.child("Admin")
                        .child(getUserID)
                        .child("Mahasiswa")
                        .push()
                        .setValue(data_mahasiswa(getNIM, getNama, getJurusan, getJenisKelamin, getAlamat))
                        .addOnCompleteListener(this) {
                            binding.nim.setText("")
                            binding.nama.setText("")
                            binding.jurusan.setText("")
                            binding.jenisKelamin.setText("")
                            binding.alamat.setText("")

                            Toast.makeText(this@MainActivity, "Data Tersimpan", Toast.LENGTH_SHORT).show()
                        }
                }
            }

            R.id.logout -> {
                AuthUI.getInstance()
                    .signOut(this)
                    .addOnCompleteListener(object : OnCompleteListener<Void> {
                        override fun onComplete(p0: Task<Void>) {
                            Toast.makeText(this@MainActivity, "Logout Berhasil", Toast.LENGTH_SHORT).show()
                            val intent = Intent(applicationContext, LoginActivity::class.java)
                            startActivity(intent)
                            finish()
                        }
                    })
            }

            R.id.showdata -> {
                startActivity(Intent(this@MainActivity, MyListData::class.java))
            }
        }
    }
}