package com.example.crudfirebase

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import android.content.DialogInterface
import android.content.Intent
import android.os.Bundle
import com.example.crudfirebase.model.data_mahasiswa

interface dataListener {
    fun onDeleteData(data: data_mahasiswa?, position: Int)
}

class RecyclerViewAdapter(
    private val listMahasiswa: ArrayList<data_mahasiswa>,
    context: Context
) : RecyclerView.Adapter<RecyclerViewAdapter.ViewHolder>() {

    private val context: Context
    var listener: dataListener? = null

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val NIM: TextView
        val Nama: TextView
        val Jurusan: TextView
        val JenisKelamin: TextView
        val Alamat: TextView
        val ListItem: LinearLayout

        init {
            NIM = itemView.findViewById(R.id.nimx)
            Nama = itemView.findViewById(R.id.namax)
            Jurusan = itemView.findViewById(R.id.jurusanx)
            JenisKelamin = itemView.findViewById(R.id.jeniskelaminx)
            Alamat = itemView.findViewById(R.id.alamatx)
            ListItem = itemView.findViewById(R.id.list_item)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val V: View = LayoutInflater.from(parent.getContext()).inflate(R.layout.view_design, parent, false)
        return ViewHolder(V)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val NIM: String? = listMahasiswa[position].nim
        val Nama: String? = listMahasiswa[position].nama
        val Jurusan: String? = listMahasiswa[position].jurusan
        val JenisKelamin: String? = listMahasiswa[position].jenisKelamin
        val Alamat: String? = listMahasiswa[position].alamat

        holder.NIM.text = "NIM: $NIM"
        holder.Nama.text = "Nama: $Nama"
        holder.Jurusan.text = "Jurusan: $Jurusan"
        holder.JenisKelamin.text = "Jenis Kelamin: $JenisKelamin"
        holder.Alamat.text = "Alamat: $Alamat"

        holder.ListItem.setOnLongClickListener { view ->
            val action = arrayOf("Update", "Delete")
            val alert: AlertDialog.Builder = AlertDialog.Builder(view.context)
            alert.setItems(action, DialogInterface.OnClickListener { _, i ->
                when (i) {
                    0 -> {
                        val bundle = Bundle()
                        bundle.putString("dataNIM", listMahasiswa[position].nim)
                        bundle.putString("dataNama", listMahasiswa[position].nama)
                        bundle.putString("dataJurusan", listMahasiswa[position].jurusan)
                        bundle.putString("dataJenisKelamin", listMahasiswa[position].jenisKelamin)
                        bundle.putString("dataAlamat", listMahasiswa[position].alamat)
                        bundle.putString("getPrimaryKey", listMahasiswa[position].key)

                        val intent = Intent(view.context, UpdateData::class.java)
                        intent.putExtras(bundle)
                        context.startActivity(intent)
                    }
                    1 -> {
                        listener?.onDeleteData(listMahasiswa[position], position)
                    }
                }
            })
            alert.create()
            alert.show()
            true
        }
    }

    override fun getItemCount(): Int {
        return listMahasiswa.size
    }

    init {
        this.context = context
        this.listener = context as MyListData
    }
}