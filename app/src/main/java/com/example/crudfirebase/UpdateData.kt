package com.example.crudfirebase

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.crudfirebase.databinding.ActivityUpdateDataBinding
import com.example.crudfirebase.model.data_mahasiswa
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

@SuppressLint("SetTextI18n")
class UpdateData : AppCompatActivity() {

    private var database: DatabaseReference? = null
    private var auth: FirebaseAuth? = null
    private var cekNIM: String? = null
    private var cekNama: String? = null
    private var cekJurusan: String? = null
    private var cekJenisKelamin: String? = null
    private var cekAlamat: String? = null
    private lateinit var binding: ActivityUpdateDataBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUpdateDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar!!.title = "Update Data"

        auth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance().reference

        data

        binding.update.setOnClickListener(object : View.OnClickListener {
            override fun onClick(v: View?) {
                cekNIM = binding.newNim.text.toString()
                cekNama = binding.newNama.text.toString()
                cekJurusan = binding.newJurusan.text.toString()
                cekJenisKelamin = binding.newJenisKelamin.text.toString()
                cekAlamat = binding.newAlamat.text.toString()

                if (isEmpty(cekNIM!!) || isEmpty(cekNama!!) || isEmpty(cekJurusan!!) || isEmpty(cekJenisKelamin!!) || isEmpty(cekAlamat!!)) {
                    Toast.makeText(
                        this@UpdateData,
                        "Data tidak boleh ada yang kosong",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val setMahasiswa = data_mahasiswa()
                    setMahasiswa.nim = binding.newNim.text.toString()
                    setMahasiswa.nama = binding.newNama.text.toString()
                    setMahasiswa.jurusan = binding.newJurusan.text.toString()
                    setMahasiswa.jenisKelamin = binding.newJenisKelamin.text.toString()
                    setMahasiswa.alamat = binding.newAlamat.text.toString()

                    updateMahasiswa(setMahasiswa)
                }
            }
        })
    }

    private fun isEmpty(s: String): Boolean {
        return TextUtils.isEmpty(s)
    }

    private val data: Unit
        get() {
            val getNIM = intent.extras!!.getString("dataNIM")
            val getNama = intent.extras!!.getString("dataNama")
            val getJurusan = intent.extras!!.getString("dataJurusan")
            val getJenisKelamin = intent.extras!!.getString("dataJenisKelamin")
            val getAlamat = intent.extras!!.getString("dataAlamat")

            binding.newNim.setText(getNIM)
            binding.newNama.setText(getNama)
            binding.newJurusan.setText(getJurusan)
            binding.newJenisKelamin.setText(getJenisKelamin)
            binding.newAlamat.setText(getAlamat)
        }

    private fun updateMahasiswa(mahasiswa: data_mahasiswa) {
        val userID = auth!!.uid
        val getKey = intent.extras!!.getString("getPrimaryKey")

        database!!.child("Admin")
            .child(userID!!)
            .child("Mahasiswa")
            .child(getKey!!)
            .setValue(mahasiswa)
            .addOnSuccessListener {
                binding.newNim.setText("")
                binding.newNama.setText("")
                binding.newJurusan.setText("")
                binding.newJenisKelamin.setText("")
                binding.newAlamat.setText("")
                Toast.makeText(this@UpdateData, "Data Berhasil diubah", Toast.LENGTH_SHORT).show()
                finish()
            }
    }
}