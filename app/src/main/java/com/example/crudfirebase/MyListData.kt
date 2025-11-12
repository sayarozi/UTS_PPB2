package com.example.crudfirebase

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.crudfirebase.databinding.ActivityMyListDataBinding
import com.example.crudfirebase.model.data_mahasiswa
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class MyListData : AppCompatActivity(), dataListener {

    private var database: FirebaseDatabase? = null
    private var adapter: RecyclerView.Adapter<*>? = null
    private var layoutManager: RecyclerView.LayoutManager? = null
    private var auth: FirebaseAuth? = null

    private var dataMahasiswa = ArrayList<data_mahasiswa>()
    private lateinit var binding: ActivityMyListDataBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMyListDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        database = FirebaseDatabase.getInstance()
        auth = FirebaseAuth.getInstance()

        myRecyclerView()

        getData()

    }

    private fun getData() {
        Toast.makeText(applicationContext, "Mohon Tunggu Sebentar...", Toast.LENGTH_LONG).show()

        val getUserID: String = auth?.currentUser?.uid.toString()
        val getReference = database!!.getReference()

        getReference.child("Admin").child(getUserID).child("Mahasiswa")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(dataSnapshot: DataSnapshot) {
                    if (dataSnapshot.exists()) {
                        dataMahasiswa.clear()

                        for (snapshot in dataSnapshot.children) {
                            // Mapping data pada DataSnapshot ke dalam objek Mahasiswa
                            val mahasiswa = snapshot.getValue(data_mahasiswa::class.java)

                            mahasiswa?.key = snapshot.key
                            dataMahasiswa.add(mahasiswa!!)
                        }

                        adapter = RecyclerViewAdapter(dataMahasiswa, this@MyListData)
                        binding.datalist.adapter = adapter
                        (adapter as RecyclerViewAdapter).notifyDataSetChanged()

                        Toast.makeText(applicationContext, "Data Berhasil Dimuat", Toast.LENGTH_LONG).show()
                    }
                }

                override fun onCancelled(databaseError: DatabaseError) {
                    Toast.makeText(applicationContext, "Data Gagal Dimuat", Toast.LENGTH_LONG).show()
                    Log.e("MyListActivity", databaseError.details + " " + databaseError.message)
                }
            })
    }

    private fun myRecyclerView() {
        layoutManager = LinearLayoutManager(this)
        binding.datalist.layoutManager = layoutManager
        binding.datalist.setHasFixedSize(true)

        val itemDecoration = DividerItemDecoration(applicationContext, DividerItemDecoration.VERTICAL)
        itemDecoration.setDrawable(ContextCompat.getDrawable(applicationContext, R.drawable.line)!!)
        binding.datalist.addItemDecoration(itemDecoration)
    }

    override fun onDeleteData(data: data_mahasiswa?, position: Int) {
        if (database != null && data?.key != null) {
            val getUserID: String = auth?.currentUser?.uid.toString()
            val getReference = database!!.getReference()

            getReference.child("Admin")
                .child(getUserID)
                .child("Mahasiswa")
                .child(data.key!!)
                .removeValue()
                .addOnSuccessListener {
                    Toast.makeText(this, "Data ${data.nama} berhasil dihapus", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener {
                    Toast.makeText(this, "Gagal menghapus data: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        } else {
            Toast.makeText(this, "Gagal mendapatkan key data.", Toast.LENGTH_SHORT).show()
        }
    }
}