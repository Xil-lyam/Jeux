package com.launcher.s23

import android.app.Activity
import android.app.AlertDialog
import android.content.*
import android.graphics.*
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.text.InputType
import android.view.*
import android.webkit.MimeTypeMap
import android.widget.*
import java.io.File
import java.security.MessageDigest

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("coffre", MODE_PRIVATE) }
    private val dir by lazy { File(filesDir, "vault").apply { mkdirs() } }
    private val cache = HashMap<String, Bitmap?>()
    private var picking = false
    private var screen = 0
    private val PICK = 42

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        lock()
    }

    override fun onStop() {
        super.onStop()
        if (!picking) lock()
    }

    override fun onBackPressed() {
        if (screen == 2) home() else super.onBackPressed()
    }

    private fun toast(s: String) = Toast.makeText(this, s, Toast.LENGTH_LONG).show()
    private fun h(s: String) = MessageDigest.getInstance("SHA-256").digest(("coffre" + s).toByteArray()).joinToString("") { "%02x".format(it) }
    private fun isVideo(f: File) = f.extension.lowercase() in setOf("mp4", "mkv", "3gp", "webm", "mov", "avi")

    private fun lock() {
        screen = 0
        val first = !prefs.contains("pin")
        val et = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            hint = if (first) "Crée un code PIN (4 chiffres min.)" else "Code PIN"
            gravity = Gravity.CENTER
        }
        val bt = Button(this).apply { text = if (first) "Créer" else "Ouvrir" }
        bt.setOnClickListener {
            val p = et.text.toString()
            if (first) {
                if (p.length >= 4) { prefs.edit().putString("pin", h(p)).apply(); home() } else toast("4 chiffres minimum")
            } else if (h(p) == prefs.getString("pin", "")) home() else toast("Code faux")
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER; setPadding(80, 80, 80, 80)
            addView(et); addView(bt)
        })
    }

    private fun thumb(f: File): Bitmap? = cache.getOrPut(f.name) {
        if (isVideo(f)) {
            val r = MediaMetadataRetriever()
            try { r.setDataSource(f.path); r.getFrameAtTime(0) } catch (e: Exception) { null } finally { r.release() }
        } else {
            BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = 4 })
        }
    }

    private fun home() {
        screen = 1
        val files = dir.listFiles()?.sortedByDescending { it.lastModified() } ?: emptyList()
        val grid = GridView(this).apply {
            numColumns = 3; horizontalSpacing = 4; verticalSpacing = 4
            adapter = object : BaseAdapter() {
                override fun getCount() = files.size
                override fun getItem(i: Int): Any = files[i]
                override fun getItemId(i: Int) = i.toLong()
                override fun getView(i: Int, v: View?, p: ViewGroup?): View {
                    val iv = ImageView(this@MainActivity)
                    iv.layoutParams = AbsListView.LayoutParams(-1, resources.displayMetrics.widthPixels / 3)
                    iv.scaleType = ImageView.ScaleType.CENTER_CROP
                    iv.setImageBitmap(thumb(files[i]))
                    return iv
                }
            }
            setOnItemClickListener { _, _, i, _ -> view(files[i]) }
        }
        val add = Button(this).apply { text = "+ Cacher photos / vidéos"; setOnClickListener { pick() } }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(add)
            addView(grid, LinearLayout.LayoutParams(-1, 0, 1f))
        })
    }

    private fun pick() {
        picking = true
        startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("image/*", "video/*"))
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        }, PICK)
    }

    override fun onActivityResult(rc: Int, res: Int, d: Intent?) {
        super.onActivityResult(rc, res, d)
        picking = false
        if (rc != PICK || res != RESULT_OK || d == null) return
        val uris = ArrayList<Uri>()
        val cd = d.clipData
        if (cd != null) { for (i in 0 until cd.itemCount) uris.add(cd.getItemAt(i).uri) } else d.data?.let { uris.add(it) }
        var ok = 0
        var noDel = 0
        for (u in uris) {
            try {
                val mime = contentResolver.getType(u) ?: ""
                val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime) ?: "bin"
                val out = File(dir, "${System.currentTimeMillis()}_$ok.$ext")
                contentResolver.openInputStream(u)!!.use { i -> out.outputStream().use { i.copyTo(it) } }
                ok++
                val del = try { DocumentsContract.deleteDocument(contentResolver, u) } catch (e: Exception) { false }
                if (!del) noDel++
            } catch (e: Exception) { }
        }
        toast("$ok caché(s)" + if (noDel > 0) ". $noDel original(aux) à supprimer à la main dans la galerie." else "")
        home()
    }

    private fun view(f: File) {
        screen = 2
        val content: View
        if (isVideo(f)) {
            val vv = VideoView(this)
            vv.setVideoPath(f.path)
            vv.setMediaController(MediaController(this).also { it.setAnchorView(vv) })
            vv.start()
            content = vv
        } else {
            val iv = ImageView(this)
            iv.setImageBitmap(BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = 2 }))
            content = iv
        }
        val bar = LinearLayout(this).apply {
            addView(Button(this@MainActivity).apply { text = "Retour"; setOnClickListener { home() } }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(Button(this@MainActivity).apply { text = "Restaurer"; setOnClickListener { restore(f) } }, LinearLayout.LayoutParams(0, -2, 1f))
            addView(Button(this@MainActivity).apply {
                text = "Supprimer"
                setOnClickListener {
                    AlertDialog.Builder(this@MainActivity).setMessage("Supprimer définitivement ?")
                        .setPositiveButton("Oui") { _, _ -> f.delete(); cache.remove(f.name); home() }
                        .setNegativeButton("Non", null).show()
                }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(content, LinearLayout.LayoutParams(-1, 0, 1f))
            addView(bar)
        })
    }

    private fun restore(f: File) {
        try {
            val vid = isVideo(f)
            val v = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, f.name)
                put(MediaStore.MediaColumns.MIME_TYPE, MimeTypeMap.getSingleton().getMimeTypeFromExtension(f.extension) ?: "image/jpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, if (vid) "Movies/Coffre" else "Pictures/Coffre")
            }
            val col = if (vid) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            val u = contentResolver.insert(col, v)!!
            contentResolver.openOutputStream(u)!!.use { o -> f.inputStream().use { it.copyTo(o) } }
            f.delete(); cache.remove(f.name)
            toast("Restauré dans la galerie")
            home()
        } catch (e: Exception) { toast("Échec de la restauration") }
    }
}
