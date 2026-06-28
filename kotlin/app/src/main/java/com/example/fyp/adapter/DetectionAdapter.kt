////////package com.example.fyp.adapter
////////
////////import android.net.Uri
////////import android.view.LayoutInflater
////////import android.view.View
////////import android.view.ViewGroup
////////import android.widget.*
////////import androidx.compose.ui.test.isSelected
////////import androidx.recyclerview.widget.RecyclerView
////////import com.example.fyp.R
////////import com.example.fyp.model.DetectionItem
////////import com.example.fyp.model.Student
////////
////////class DetectionAdapter(
////////    private var list: ArrayList<DetectionItem>,
////////    var selectionMode: Boolean,
////////    private val onStudentSelect: (DetectionItem, Student, Boolean) -> Unit
////////) : RecyclerView.Adapter<DetectionAdapter.ViewHolder>() {
////////
////////    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
////////
////////        val txtActivity: TextView = itemView.findViewById(R.id.txtActivity)
////////        val txtLocation: TextView = itemView.findViewById(R.id.txtLocation)
////////        val txtSection: TextView = itemView.findViewById(R.id.txtSection)
////////        val studentContainer: LinearLayout = itemView.findViewById(R.id.studentContainer)
////////        val videoView: VideoView = itemView.findViewById(R.id.videoView)
////////    }
////////
////////    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
////////        val view = LayoutInflater.from(parent.context)
////////            .inflate(R.layout.item_detection, parent, false)
////////        return ViewHolder(view)
////////    }
////////
////////    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
////////
////////        val item = list[position]
////////
////////        holder.txtActivity.text = "Activity: ${item.detectedActivity ?: "-"}"
////////        holder.txtLocation.text = "Location: ${item.location ?: "-"}"
////////
////////        val firstStudent = item.students?.firstOrNull()
////////
////////        holder.txtSection.text =
////////            "Section: ${firstStudent?.section ?: "-"} | Semester: ${firstStudent?.semester ?: "-"}\nAccuracy: ${item.accuracy ?: 0.0}%"
////////
////////        // ================= VIDEO =================
////////        val videoUrl = item.videoPath
////////
////////        holder.videoView.stopPlayback()
////////
////////        if (videoUrl.isNullOrEmpty()) {
////////            holder.videoView.visibility = View.GONE
////////        } else {
////////
////////            holder.videoView.visibility = View.VISIBLE
////////
////////            val uri = Uri.parse(videoUrl)
////////            holder.videoView.setVideoURI(uri)
////////
////////            holder.videoView.setOnPreparedListener { mp ->
////////                mp.isLooping = true
////////            }
////////
////////            holder.videoView.setOnErrorListener { _, _, _ ->
////////                Toast.makeText(
////////                    holder.itemView.context,
////////                    "Video cannot play",
////////                    Toast.LENGTH_SHORT
////////                ).show()
////////                true
////////            }
////////
////////            holder.videoView.setOnClickListener {
////////                try {
////////                    if (holder.videoView.isPlaying) {
////////                        holder.videoView.pause()
////////                    } else {
////////                        holder.videoView.start()
////////                    }
////////                } catch (e: Exception) {
////////                    e.printStackTrace()
////////                }
////////            }
////////        }
////////
////////        // ================= STUDENTS =================
////////        holder.studentContainer.removeAllViews()
////////
////////        item.students?.forEach { student ->
////////
////////            val row = LinearLayout(holder.itemView.context).apply {
////////                orientation = LinearLayout.HORIZONTAL
////////            }
////////
////////            val checkBox = CheckBox(holder.itemView.context).apply {
////////
////////                // ✅ FIX: selectionMode properly control visibility
////////                visibility = if (selectionMode) View.VISIBLE else View.GONE
////////
////////                // ✅ FIX: restore previous state
////////                isChecked = student.isSelected
////////            }
////////
////////            val textView = TextView(holder.itemView.context).apply {
////////                text = "${student.studentName} (${student.registrationNumber})"
////////                textSize = 15f
////////            }
////////
////////            row.addView(checkBox)
////////            row.addView(textView)
////////            holder.studentContainer.addView(row)
////////
////////            // 🔥 IMPORTANT FIX (avoid double trigger bug)
////////            checkBox.setOnCheckedChangeListener(null)
////////
////////            checkBox.setOnCheckedChangeListener { _, isChecked ->
////////                student.isSelected = isChecked
////////                onStudentSelect(item, student, isChecked)
////////            }
////////        }
////////    }
////////
////////    override fun getItemCount(): Int = list.size
////////
////////    // Optional helper (future use)
////////    fun updateData(newList: ArrayList<DetectionItem>) {
////////        list = newList
////////        notifyDataSetChanged()
////////    }
////////}
//////
//////package com.example.fyp.adapter
//////
//////import android.net.Uri
//////import android.view.LayoutInflater
//////import android.view.View
//////import android.view.ViewGroup
//////import android.widget.*
//////import androidx.recyclerview.widget.RecyclerView
//////import com.example.fyp.R
//////import com.example.fyp.model.DetectionItem
//////import com.example.fyp.model.Student
//////
//////class DetectionAdapter(
//////    private var list: ArrayList<DetectionItem>,
//////    var selectionMode: Boolean,
//////    private val onStudentSelect: (DetectionItem, Student, Boolean) -> Unit
//////) : RecyclerView.Adapter<DetectionAdapter.ViewHolder>() {
//////
//////    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//////
//////        val txtActivity: TextView = itemView.findViewById(R.id.txtActivity)
//////        val txtLocation: TextView = itemView.findViewById(R.id.txtLocation)
//////        val txtSection: TextView = itemView.findViewById(R.id.txtSection)
//////        val studentContainer: LinearLayout = itemView.findViewById(R.id.studentContainer)
//////        val videoView: VideoView = itemView.findViewById(R.id.videoView)
//////    }
//////
//////    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//////        val view = LayoutInflater.from(parent.context)
//////            .inflate(R.layout.item_detection, parent, false)
//////        return ViewHolder(view)
//////    }
//////
//////    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//////
//////        val item = list[position]
//////
//////        holder.txtActivity.text = "Activity: ${item.detectedActivity ?: "-"}"
//////        holder.txtLocation.text = "Location: ${item.location ?: "-"}"
//////
//////        val firstStudent = item.students?.firstOrNull()
//////
//////        holder.txtSection.text =
//////            "Section: ${firstStudent?.section ?: "-"} | Semester: ${firstStudent?.semester ?: "-"}\nAccuracy: ${item.accuracy ?: 0.0}%"
//////
//////        // ================= VIDEO =================
//////        val videoUrl = item.videoPath
//////
//////        holder.videoView.stopPlayback()
//////
//////        if (videoUrl.isNullOrEmpty()) {
//////            holder.videoView.visibility = View.GONE
//////        } else {
//////
//////            holder.videoView.visibility = View.VISIBLE
//////
//////            val uri = Uri.parse(videoUrl)
//////            holder.videoView.setVideoURI(uri)
//////
//////            holder.videoView.setOnPreparedListener { mp ->
//////                mp.isLooping = true
//////            }
//////
//////            holder.videoView.setOnErrorListener { _, _, _ ->
//////                Toast.makeText(
//////                    holder.itemView.context,
//////                    "Video cannot play",
//////                    Toast.LENGTH_SHORT
//////                ).show()
//////                true
//////            }
//////
//////            holder.videoView.setOnClickListener {
//////                try {
//////                    if (holder.videoView.isPlaying) {
//////                        holder.videoView.pause()
//////                    } else {
//////                        holder.videoView.start()
//////                    }
//////                } catch (e: Exception) {
//////                    e.printStackTrace()
//////                }
//////            }
//////        }
//////
//////        // ================= STUDENTS =================
//////        holder.studentContainer.removeAllViews()
//////
//////        item.students?.forEach { student ->
//////
//////            val row = LinearLayout(holder.itemView.context).apply {
//////                orientation = LinearLayout.HORIZONTAL
//////            }
//////
//////            val checkBox = CheckBox(holder.itemView.context).apply {
//////
//////                // 🔥 ONLY THIS CONTROL SHOW/HIDE
//////                visibility = if (selectionMode) View.VISIBLE else View.GONE
//////
//////                isChecked = student.isSelected
//////            }
//////
//////            val textView = TextView(holder.itemView.context).apply {
//////                text = "${student.studentName} (${student.registrationNumber})"
//////                textSize = 15f
//////            }
//////
//////            row.addView(checkBox)
//////            row.addView(textView)
//////            holder.studentContainer.addView(row)
//////
//////            checkBox.setOnCheckedChangeListener(null)
//////
//////            checkBox.setOnCheckedChangeListener { _, isChecked ->
//////                student.isSelected = isChecked
//////                onStudentSelect(item, student, isChecked)
//////            }
//////        }
//////    }
//////
//////    override fun getItemCount(): Int = list.size
//////}
////
////
//////package com.example.fyp.adapter
//////
//////import android.net.Uri
//////import android.util.Log
//////import android.view.LayoutInflater
//////import android.view.View
//////import android.view.ViewGroup
//////import android.widget.CheckBox
//////import android.widget.LinearLayout
//////import android.widget.MediaController
//////import android.widget.TextView
//////import android.widget.Toast
//////import android.widget.VideoView
//////import androidx.recyclerview.widget.RecyclerView
//////import com.example.fyp.R
//////import com.example.fyp.api.ApiClient
//////import com.example.fyp.model.DetectionItem
//////import com.example.fyp.model.Student
//////
//////class DetectionAdapter(
//////    private var list: ArrayList<DetectionItem>,
//////    var selectionMode: Boolean,
//////    private val onStudentSelect: (DetectionItem, Student, Boolean) -> Unit
//////) : RecyclerView.Adapter<DetectionAdapter.ViewHolder>() {
//////
//////    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//////        val txtActivity: TextView = itemView.findViewById(R.id.txtActivity)
//////        val txtLocation: TextView = itemView.findViewById(R.id.txtLocation)
//////        val txtSection: TextView = itemView.findViewById(R.id.txtSection)
//////        val studentContainer: LinearLayout = itemView.findViewById(R.id.studentContainer)
//////        val videoView: VideoView = itemView.findViewById(R.id.videoView)
//////    }
//////
//////    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//////        val view = LayoutInflater.from(parent.context)
//////            .inflate(R.layout.item_detection, parent, false)
//////
//////        return ViewHolder(view)
//////    }
//////
//////    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//////
//////        val item = list[position]
//////
//////        holder.txtActivity.text = "Activity: ${item.detectedActivity ?: "-"}"
//////        holder.txtLocation.text = "Location: ${item.location ?: "-"}"
//////
//////        val firstStudent = item.students?.firstOrNull()
//////
//////        holder.txtSection.text =
//////            "Section: ${firstStudent?.section ?: "-"} | Semester: ${firstStudent?.semester ?: "-"}\nAccuracy: ${item.accuracy ?: 0.0}%"
//////
//////        setupVideo(holder, item)
//////
//////        holder.studentContainer.removeAllViews()
//////
//////        item.students?.forEach { student ->
//////
//////            val row = LinearLayout(holder.itemView.context).apply {
//////                orientation = LinearLayout.HORIZONTAL
//////            }
//////
//////            val checkBox = CheckBox(holder.itemView.context).apply {
//////                visibility = if (selectionMode) View.VISIBLE else View.GONE
//////                isChecked = student.isSelected
//////            }
//////
//////            val textView = TextView(holder.itemView.context).apply {
//////                text = "${student.studentName} (${student.registrationNumber})"
//////                textSize = 15f
//////            }
//////
//////            row.addView(checkBox)
//////            row.addView(textView)
//////            holder.studentContainer.addView(row)
//////
//////            checkBox.setOnCheckedChangeListener(null)
//////
//////            checkBox.setOnCheckedChangeListener { _, isChecked ->
//////                student.isSelected = isChecked
//////                onStudentSelect(item, student, isChecked)
//////            }
//////        }
//////    }
//////
//////    private fun setupVideo(holder: ViewHolder, item: DetectionItem) {
//////
//////        val videoUrl = getPlayableVideoUrl(item)
//////
//////        Log.d("ALERT_VIDEO", "Raw videoPath: ${item.videoPath}")
//////        Log.d("ALERT_VIDEO", "Raw videoUrl: ${item.videoUrl}")
//////        Log.d("ALERT_VIDEO", "Final playable URL: $videoUrl")
//////
//////        holder.videoView.stopPlayback()
//////        holder.videoView.setMediaController(null)
//////        holder.videoView.setOnPreparedListener(null)
//////        holder.videoView.setOnErrorListener(null)
//////        holder.videoView.setOnClickListener(null)
//////
//////        if (videoUrl.isNullOrEmpty()) {
//////            holder.videoView.visibility = View.GONE
//////            return
//////        }
//////
//////        holder.videoView.visibility = View.VISIBLE
//////
//////        val mediaController = MediaController(holder.itemView.context)
//////        mediaController.setAnchorView(holder.videoView)
//////
//////        holder.videoView.setMediaController(mediaController)
//////        holder.videoView.setVideoURI(Uri.parse(videoUrl))
//////        holder.videoView.requestFocus()
//////
//////        holder.videoView.setOnPreparedListener { mp ->
//////            mp.isLooping = false
//////            mp.setVolume(1f, 1f)
//////
//////            // Show first video frame instead of black screen
//////            holder.videoView.seekTo(1)
//////
//////            Toast.makeText(
//////                holder.itemView.context,
//////                "Tap video to play",
//////                Toast.LENGTH_SHORT
//////            ).show()
//////
//////            // If you want auto-play, uncomment this line:
//////            // holder.videoView.start()
//////        }
//////
//////        holder.videoView.setOnClickListener {
//////            try {
//////                if (holder.videoView.isPlaying) {
//////                    holder.videoView.pause()
//////                } else {
//////                    holder.videoView.start()
//////                }
//////            } catch (e: Exception) {
//////                Log.e("ALERT_VIDEO", "Play/Pause error: ${e.message}")
//////            }
//////        }
//////
//////        holder.videoView.setOnErrorListener { _, what, extra ->
//////            Log.e("ALERT_VIDEO", "Video error what=$what extra=$extra url=$videoUrl")
//////
//////            Toast.makeText(
//////                holder.itemView.context,
//////                "Video cannot play. Check video URL/server.",
//////                Toast.LENGTH_LONG
//////            ).show()
//////
//////            true
//////        }
//////    }
//////
//////    private fun getPlayableVideoUrl(item: DetectionItem): String? {
//////
//////        val rawUrl = item.videoUrl ?: item.videoPath ?: return null
//////
//////        var cleanUrl = rawUrl
//////            .trim()
//////            .replace("\\", "/")
//////
//////        if (cleanUrl.isEmpty()) return null
//////
//////        // If backend sends localhost/127.0.0.1, Android phone cannot access it.
//////        cleanUrl = cleanUrl
//////            .replace("http://127.0.0.1:5000/", ApiClient.BASE_URL)
//////            .replace("http://localhost:5000/", ApiClient.BASE_URL)
//////
//////        val finalUrl = when {
//////            cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://") -> {
//////                cleanUrl
//////            }
//////
//////            cleanUrl.startsWith("/") -> {
//////                ApiClient.BASE_URL.removeSuffix("/") + cleanUrl
//////            }
//////
//////            cleanUrl.contains("uploads/") -> {
//////                ApiClient.BASE_URL + cleanUrl.substring(cleanUrl.indexOf("uploads/"))
//////            }
//////
//////            cleanUrl.contains("static/") -> {
//////                ApiClient.BASE_URL + cleanUrl.substring(cleanUrl.indexOf("static/"))
//////            }
//////
//////            else -> {
//////                ApiClient.BASE_URL + cleanUrl.removePrefix("/")
//////            }
//////        }
//////
//////        return finalUrl.replace(" ", "%20")
//////    }
//////
//////    override fun onViewRecycled(holder: ViewHolder) {
//////        super.onViewRecycled(holder)
//////        holder.videoView.stopPlayback()
//////    }
//////
//////    override fun getItemCount(): Int = list.size
//////}
////
////
////
////package com.example.fyp.adapter
////
////import android.net.Uri
////import android.util.Log
////import android.view.LayoutInflater
////import android.view.View
////import android.view.ViewGroup
////import android.widget.CheckBox
////import android.widget.LinearLayout
////import android.widget.TextView
////import android.widget.Toast
////import androidx.media3.common.MediaItem
////import androidx.media3.common.PlaybackException
////import androidx.media3.common.Player
////import androidx.media3.exoplayer.ExoPlayer
////import androidx.media3.ui.PlayerView
////import androidx.recyclerview.widget.RecyclerView
////import com.example.fyp.R
////import com.example.fyp.api.ApiClient
////import com.example.fyp.model.DetectionItem
////import com.example.fyp.model.Student
////
////class DetectionAdapter(
////    private var list: ArrayList<DetectionItem>,
////    var selectionMode: Boolean,
////    private val onStudentSelect: (DetectionItem, Student, Boolean) -> Unit
////) : RecyclerView.Adapter<DetectionAdapter.ViewHolder>() {
////
////    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
////
////        val txtActivity: TextView = itemView.findViewById(R.id.txtActivity)
////        val txtLocation: TextView = itemView.findViewById(R.id.txtLocation)
////        val txtSection: TextView = itemView.findViewById(R.id.txtSection)
////        val studentContainer: LinearLayout = itemView.findViewById(R.id.studentContainer)
////        val playerView: PlayerView = itemView.findViewById(R.id.playerView)
////
////        var player: ExoPlayer? = null
////    }
////
////    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
////        val view = LayoutInflater.from(parent.context)
////            .inflate(R.layout.item_detection, parent, false)
////
////        return ViewHolder(view)
////    }
////
////    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
////        val item = list[position]
////
////        holder.txtActivity.text = "Activity: ${item.detectedActivity ?: "-"}"
////        holder.txtLocation.text = "Location: ${item.location ?: "-"}"
////
////        val firstStudent = item.students?.firstOrNull()
////
////        holder.txtSection.text =
////            "Section: ${firstStudent?.section ?: "-"} | Semester: ${firstStudent?.semester ?: "-"}\nAccuracy: ${item.accuracy ?: 0.0}%"
////
////        setupVideo(holder, item)
////        setupStudents(holder, item)
////    }
////
////    private fun setupVideo(holder: ViewHolder, item: DetectionItem) {
////        val videoUrl = getPlayableVideoUrl(item)
////
////        Log.d("ALERT_VIDEO", "videoPath = ${item.videoPath}")
////        Log.d("ALERT_VIDEO", "videoUrl = ${item.videoUrl}")
////        Log.d("ALERT_VIDEO", "finalUrl = $videoUrl")
////
////        releasePlayer(holder)
////
////        if (videoUrl.isNullOrEmpty()) {
////            holder.playerView.visibility = View.GONE
////            return
////        }
////
////        holder.playerView.visibility = View.VISIBLE
////        holder.playerView.keepScreenOn = true
////        holder.playerView.useController = true
////
////        val context = holder.itemView.context
////
////        val player = ExoPlayer.Builder(context).build()
////        holder.player = player
////        holder.playerView.player = player
////
////        val mediaItem = MediaItem.fromUri(Uri.parse(videoUrl))
////
////        player.setMediaItem(mediaItem)
////        player.repeatMode = Player.REPEAT_MODE_OFF
////        player.playWhenReady = false
////        player.prepare()
////
////        holder.playerView.setOnClickListener {
////            try {
////                if (player.isPlaying) {
////                    player.pause()
////                } else {
////                    player.play()
////                }
////            } catch (e: Exception) {
////                Log.e("ALERT_VIDEO", "Play/Pause error: ${e.message}")
////            }
////        }
////
////        player.addListener(object : Player.Listener {
////
////            override fun onPlaybackStateChanged(playbackState: Int) {
////                when (playbackState) {
////                    Player.STATE_READY -> {
////                        Log.d("ALERT_VIDEO", "Video ready")
////                    }
////
////                    Player.STATE_BUFFERING -> {
////                        Log.d("ALERT_VIDEO", "Video buffering")
////                    }
////
////                    Player.STATE_ENDED -> {
////                        Log.d("ALERT_VIDEO", "Video ended")
////                    }
////
////                    Player.STATE_IDLE -> {
////                        Log.d("ALERT_VIDEO", "Video idle")
////                    }
////                }
////            }
////
////            override fun onPlayerError(error: PlaybackException) {
////                Log.e("ALERT_VIDEO", "Player error: ${error.message}")
////
////                Toast.makeText(
////                    context,
////                    "Video error: ${error.message}",
////                    Toast.LENGTH_LONG
////                ).show()
////            }
////        })
////    }
////
////    private fun setupStudents(holder: ViewHolder, item: DetectionItem) {
////        holder.studentContainer.removeAllViews()
////
////        item.students?.forEach { student ->
////
////            val row = LinearLayout(holder.itemView.context).apply {
////                orientation = LinearLayout.HORIZONTAL
////            }
////
////            val checkBox = CheckBox(holder.itemView.context).apply {
////                visibility = if (selectionMode) View.VISIBLE else View.GONE
////                isChecked = student.isSelected
////            }
////
////            val textView = TextView(holder.itemView.context).apply {
////                text = "${student.studentName} (${student.registrationNumber})"
////                textSize = 15f
////            }
////
////            row.addView(checkBox)
////            row.addView(textView)
////            holder.studentContainer.addView(row)
////
////            checkBox.setOnCheckedChangeListener(null)
////
////            checkBox.setOnCheckedChangeListener { _, isChecked ->
////                student.isSelected = isChecked
////                onStudentSelect(item, student, isChecked)
////            }
////        }
////    }
////
////    private fun getPlayableVideoUrl(item: DetectionItem): String? {
////        val rawUrl = item.videoUrl ?: item.videoPath ?: return null
////
////        var cleanUrl = rawUrl
////            .trim()
////            .replace("\\", "/")
////
////        if (cleanUrl.isEmpty()) return null
////
////        cleanUrl = cleanUrl
////            .replace("http://127.0.0.1:5000/", ApiClient.BASE_URL)
////            .replace("http://localhost:5000/", ApiClient.BASE_URL)
////
////        val finalUrl = when {
////            cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://") -> {
////                cleanUrl
////            }
////
////            cleanUrl.startsWith("/") -> {
////                ApiClient.BASE_URL.removeSuffix("/") + cleanUrl
////            }
////
////            cleanUrl.contains("uploads/") -> {
////                ApiClient.BASE_URL + cleanUrl.substring(cleanUrl.indexOf("uploads/"))
////            }
////
////            cleanUrl.contains("static/") -> {
////                ApiClient.BASE_URL + cleanUrl.substring(cleanUrl.indexOf("static/"))
////            }
////
////            else -> {
////                ApiClient.BASE_URL + cleanUrl.removePrefix("/")
////            }
////        }
////
////        return finalUrl.replace(" ", "%20")
////    }
////
////    private fun releasePlayer(holder: ViewHolder) {
////        holder.playerView.player = null
////        holder.player?.release()
////        holder.player = null
////    }
////
////    override fun onViewRecycled(holder: ViewHolder) {
////        releasePlayer(holder)
////        super.onViewRecycled(holder)
////    }
////
////    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
////        super.onDetachedFromRecyclerView(recyclerView)
////    }
////
////    override fun getItemCount(): Int {
////        return list.size
////    }
////
////    fun updateData(newList: ArrayList<DetectionItem>) {
////        list = newList
////        notifyDataSetChanged()
////    }
////}
//
//
////package com.example.fyp.adapter
////
////import android.net.Uri
////import android.util.Log
////import android.view.LayoutInflater
////import android.view.View
////import android.view.ViewGroup
////import android.widget.CheckBox
////import android.widget.LinearLayout
////import android.widget.TextView
////import android.widget.Toast
////import androidx.media3.common.MediaItem
////import androidx.media3.common.PlaybackException
////import androidx.media3.common.Player
////import androidx.media3.exoplayer.ExoPlayer
////import androidx.media3.ui.PlayerView
////import androidx.recyclerview.widget.RecyclerView
////import com.example.fyp.R
////import com.example.fyp.api.ApiClient
////import com.example.fyp.model.DetectionItem
////import com.example.fyp.model.Student
////
////class DetectionAdapter(
////    private var list: ArrayList<DetectionItem>,
////    var selectionMode: Boolean,
////    private val onStudentSelect: (DetectionItem, Student, Boolean) -> Unit
////) : RecyclerView.Adapter<DetectionAdapter.ViewHolder>() {
////
////    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
////
////        val txtActivity: TextView = itemView.findViewById(R.id.txtActivity)
////        val txtLocation: TextView = itemView.findViewById(R.id.txtLocation)
////        val txtSection: TextView = itemView.findViewById(R.id.txtSection)
////        val studentContainer: LinearLayout = itemView.findViewById(R.id.studentContainer)
////        val playerView: PlayerView = itemView.findViewById(R.id.playerView)
////
////        var player: ExoPlayer? = null
////    }
////
////    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
////        val view = LayoutInflater.from(parent.context)
////            .inflate(R.layout.item_detection, parent, false)
////
////        return ViewHolder(view)
////    }
////
////    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
////        val item = list[position]
////
////        holder.txtActivity.text = "Activity: ${item.detectedActivity ?: "-"}"
////        holder.txtLocation.text = "Location: ${item.location ?: "-"}"
////
////        val firstStudent = item.students?.firstOrNull()
////
////        holder.txtSection.text =
////            "Section: ${firstStudent?.section ?: "-"} | Semester: ${firstStudent?.semester ?: "-"}\nAccuracy: ${item.accuracy ?: 0.0}%"
////
////        setupVideo(holder, item)
////        setupStudents(holder, item)
////    }
////
////    private fun setupVideo(holder: ViewHolder, item: DetectionItem) {
////        val videoUrl = getPlayableVideoUrl(item)
////
////        Log.d("ALERT_VIDEO", "videoPath = ${item.videoPath}")
////        Log.d("ALERT_VIDEO", "videoUrl = ${item.videoUrl}")
////        Log.d("ALERT_VIDEO", "finalUrl = $videoUrl")
////
////        releasePlayer(holder)
////
////        if (videoUrl.isNullOrEmpty()) {
////            holder.playerView.visibility = View.GONE
////            return
////        }
////
////        holder.playerView.visibility = View.VISIBLE
////        holder.playerView.useController = true
////        holder.playerView.keepScreenOn = true
////
////        val context = holder.itemView.context
////
////        val player = ExoPlayer.Builder(context).build()
////        holder.player = player
////        holder.playerView.player = player
////
////        val mediaItem = MediaItem.fromUri(Uri.parse(videoUrl))
////
////        player.setMediaItem(mediaItem)
////        player.repeatMode = Player.REPEAT_MODE_OFF
////        player.playWhenReady = false
////        player.prepare()
////
////        holder.playerView.setOnClickListener {
////            try {
////                if (player.isPlaying) {
////                    player.pause()
////                } else {
////                    player.play()
////                }
////            } catch (e: Exception) {
////                Log.e("ALERT_VIDEO", "Play/Pause error: ${e.message}")
////            }
////        }
////
////        player.addListener(object : Player.Listener {
////
////            override fun onPlaybackStateChanged(playbackState: Int) {
////                when (playbackState) {
////                    Player.STATE_READY -> {
////                        Log.d("ALERT_VIDEO", "Video ready")
////                    }
////
////                    Player.STATE_BUFFERING -> {
////                        Log.d("ALERT_VIDEO", "Video buffering")
////                    }
////
////                    Player.STATE_ENDED -> {
////                        Log.d("ALERT_VIDEO", "Video ended")
////                    }
////
////                    Player.STATE_IDLE -> {
////                        Log.d("ALERT_VIDEO", "Video idle")
////                    }
////                }
////            }
////
////            override fun onPlayerError(error: PlaybackException) {
////                Log.e("ALERT_VIDEO", "Player error: ${error.message}")
////
////                Toast.makeText(
////                    context,
////                    "Video error: ${error.message}",
////                    Toast.LENGTH_LONG
////                ).show()
////            }
////        })
////    }
////
////    private fun setupStudents(holder: ViewHolder, item: DetectionItem) {
////        holder.studentContainer.removeAllViews()
////
////        item.students?.forEach { student ->
////
////            val row = LinearLayout(holder.itemView.context).apply {
////                orientation = LinearLayout.HORIZONTAL
////            }
////
////            val checkBox = CheckBox(holder.itemView.context).apply {
////                visibility = if (selectionMode) View.VISIBLE else View.GONE
////                isChecked = student.isSelected
////            }
////
////            val textView = TextView(holder.itemView.context).apply {
////                text = "${student.studentName} (${student.registrationNumber})"
////                textSize = 15f
////            }
////
////            row.addView(checkBox)
////            row.addView(textView)
////            holder.studentContainer.addView(row)
////
////            checkBox.setOnCheckedChangeListener(null)
////
////            checkBox.setOnCheckedChangeListener { _, isChecked ->
////                student.isSelected = isChecked
////                onStudentSelect(item, student, isChecked)
////            }
////        }
////    }
////
////    private fun getPlayableVideoUrl(item: DetectionItem): String? {
////        val rawUrl = item.videoUrl ?: item.videoPath ?: return null
////
////        var cleanUrl = rawUrl
////            .trim()
////            .replace("\\", "/")
////
////        if (cleanUrl.isEmpty()) return null
////
////        cleanUrl = cleanUrl
////            .replace("http://127.0.0.1:5000/", ApiClient.BASE_URL)
////            .replace("http://localhost:5000/", ApiClient.BASE_URL)
////
////        val finalUrl = when {
////            cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://") -> {
////                cleanUrl
////            }
////
////            cleanUrl.startsWith("/") -> {
////                ApiClient.BASE_URL.removeSuffix("/") + cleanUrl
////            }
////
////            cleanUrl.contains("uploads/") -> {
////                ApiClient.BASE_URL + cleanUrl.substring(cleanUrl.indexOf("uploads/"))
////            }
////
////            cleanUrl.contains("static/") -> {
////                ApiClient.BASE_URL + cleanUrl.substring(cleanUrl.indexOf("static/"))
////            }
////
////            else -> {
////                ApiClient.BASE_URL + cleanUrl.removePrefix("/")
////            }
////        }
////
////        return finalUrl.replace(" ", "%20")
////    }
////
////    private fun releasePlayer(holder: ViewHolder) {
////        holder.playerView.player = null
////        holder.player?.release()
////        holder.player = null
////    }
////
////    override fun onViewRecycled(holder: ViewHolder) {
////        releasePlayer(holder)
////        super.onViewRecycled(holder)
////    }
////
////    override fun getItemCount(): Int {
////        return list.size
////    }
////
////    fun updateData(newList: ArrayList<DetectionItem>) {
////        list = newList
////        notifyDataSetChanged()
////    }
////}
//
//package com.example.fyp.adapter
//
//import android.net.Uri
//import android.util.Log
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import android.widget.CheckBox
//import android.widget.LinearLayout
//import android.widget.TextView
//import android.widget.Toast
//import androidx.media3.common.MediaItem
//import androidx.media3.common.PlaybackException
//import androidx.media3.common.Player
//import androidx.media3.exoplayer.ExoPlayer
//import androidx.media3.ui.PlayerView
//import androidx.recyclerview.widget.RecyclerView
//import com.example.fyp.R
//import com.example.fyp.api.ApiClient
//import com.example.fyp.model.DetectionItem
//import com.example.fyp.model.Student
//
//class DetectionAdapter(
//    private var list: ArrayList<DetectionItem>,
//    var selectionMode: Boolean,
//    private val onStudentSelect: (DetectionItem, Student, Boolean) -> Unit
//) : RecyclerView.Adapter<DetectionAdapter.ViewHolder>() {
//
//    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
//
//        val txtActivity: TextView = itemView.findViewById(R.id.txtActivity)
//        val txtLocation: TextView = itemView.findViewById(R.id.txtLocation)
//        val txtSection: TextView = itemView.findViewById(R.id.txtSection)
//        val studentContainer: LinearLayout = itemView.findViewById(R.id.studentContainer)
//        val playerView: PlayerView = itemView.findViewById(R.id.playerView)
//
//        var player: ExoPlayer? = null
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
//        val view = LayoutInflater.from(parent.context)
//            .inflate(R.layout.item_detection, parent, false)
//
//        return ViewHolder(view)
//    }
//
//    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
//        val item = list[position]
//
//        holder.txtActivity.text = "Activity: ${item.detectedActivity ?: "-"}"
//        holder.txtLocation.text = "Location: ${item.location ?: "-"}"
//
//        val firstStudent = item.students?.firstOrNull()
//
//        holder.txtSection.text =
//            "Section: ${firstStudent?.section ?: "-"} | Semester: ${firstStudent?.semester ?: "-"}\nAccuracy: ${item.accuracy ?: 0.0}%"
//
//        setupVideo(holder, item)
//        setupStudents(holder, item)
//    }
//
//    private fun setupVideo(holder: ViewHolder, item: DetectionItem) {
//        val videoUrl = getPlayableVideoUrl(item)
//
//        Log.d("ALERT_VIDEO", "videoPath = ${item.videoPath}")
//        Log.d("ALERT_VIDEO", "videoUrl = ${item.videoUrl}")
//        Log.d("ALERT_VIDEO", "finalUrl = $videoUrl")
//
//        releasePlayer(holder)
//
//        if (videoUrl.isNullOrEmpty()) {
//            holder.playerView.visibility = View.GONE
//            return
//        }
//
//        holder.playerView.visibility = View.VISIBLE
//        holder.playerView.useController = true
//        holder.playerView.keepScreenOn = true
//
//        val context = holder.itemView.context
//
//        val player = ExoPlayer.Builder(context).build()
//        holder.player = player
//        holder.playerView.player = player
//
//        val mediaItem = MediaItem.fromUri(Uri.parse(videoUrl))
//
//        player.setMediaItem(mediaItem)
//        player.repeatMode = Player.REPEAT_MODE_OFF
//        player.playWhenReady = false
//        player.prepare()
//
//        holder.playerView.setOnClickListener {
//            try {
//                if (player.isPlaying) {
//                    player.pause()
//                } else {
//                    player.play()
//                }
//            } catch (e: Exception) {
//                Log.e("ALERT_VIDEO", "Play/Pause error: ${e.message}")
//            }
//        }
//
//        player.addListener(object : Player.Listener {
//
//            override fun onPlaybackStateChanged(playbackState: Int) {
//                when (playbackState) {
//                    Player.STATE_READY -> {
//                        Log.d("ALERT_VIDEO", "Video ready")
//                    }
//
//                    Player.STATE_BUFFERING -> {
//                        Log.d("ALERT_VIDEO", "Video buffering")
//                    }
//
//                    Player.STATE_ENDED -> {
//                        Log.d("ALERT_VIDEO", "Video ended")
//                    }
//
//                    Player.STATE_IDLE -> {
//                        Log.d("ALERT_VIDEO", "Video idle")
//                    }
//                }
//            }
//
//            override fun onPlayerError(error: PlaybackException) {
//                Log.e("ALERT_VIDEO", "Player error: ${error.message}")
//
//                Toast.makeText(
//                    context,
//                    "Video error: ${error.message}",
//                    Toast.LENGTH_LONG
//                ).show()
//            }
//        })
//    }
//
//    private fun setupStudents(holder: ViewHolder, item: DetectionItem) {
//        holder.studentContainer.removeAllViews()
//
//        item.students?.forEach { student ->
//
//            val row = LinearLayout(holder.itemView.context).apply {
//                orientation = LinearLayout.HORIZONTAL
//            }
//
//            val checkBox = CheckBox(holder.itemView.context).apply {
//                visibility = if (selectionMode) View.VISIBLE else View.GONE
//                isChecked = student.isSelected
//            }
//
//            val textView = TextView(holder.itemView.context).apply {
//                text = "${student.studentName} (${student.registrationNumber})"
//                textSize = 15f
//            }
//
//            row.addView(checkBox)
//            row.addView(textView)
//            holder.studentContainer.addView(row)
//
//            checkBox.setOnCheckedChangeListener(null)
//
//            checkBox.setOnCheckedChangeListener { _, isChecked ->
//                student.isSelected = isChecked
//                onStudentSelect(item, student, isChecked)
//            }
//        }
//    }
//
//    private fun getPlayableVideoUrl(item: DetectionItem): String? {
//        val rawUrl = item.videoUrl ?: item.videoPath ?: return null
//
//        var cleanUrl = rawUrl
//            .trim()
//            .replace("\\", "/")
//
//        if (cleanUrl.isEmpty()) return null
//
//        cleanUrl = cleanUrl
//            .replace("http://127.0.0.1:5000/", ApiClient.BASE_URL)
//            .replace("http://localhost:5000/", ApiClient.BASE_URL)
//
//        val finalUrl = when {
//            cleanUrl.startsWith("http://") || cleanUrl.startsWith("https://") -> {
//                cleanUrl
//            }
//
//            cleanUrl.startsWith("/") -> {
//                ApiClient.BASE_URL.removeSuffix("/") + cleanUrl
//            }
//
//            cleanUrl.contains("uploads/") -> {
//                ApiClient.BASE_URL + cleanUrl.substring(cleanUrl.indexOf("uploads/"))
//            }
//
//            cleanUrl.contains("static/") -> {
//                ApiClient.BASE_URL + cleanUrl.substring(cleanUrl.indexOf("static/"))
//            }
//
//            else -> {
//                ApiClient.BASE_URL + cleanUrl.removePrefix("/")
//            }
//        }
//
//        return finalUrl.replace(" ", "%20")
//    }
//
//    private fun releasePlayer(holder: ViewHolder) {
//        holder.playerView.player = null
//        holder.player?.release()
//        holder.player = null
//    }
//
//    override fun onViewRecycled(holder: ViewHolder) {
//        releasePlayer(holder)
//        super.onViewRecycled(holder)
//    }
//
//    override fun getItemCount(): Int {
//        return list.size
//    }
//
//    fun updateData(newList: ArrayList<DetectionItem>) {
//        list = newList
//        notifyDataSetChanged()
//    }
//}
package com.example.fyp.adapter

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.RecyclerView
import com.example.fyp.R
import com.example.fyp.api.ApiClient
import com.example.fyp.model.AddStudentRequest
import com.example.fyp.model.DetectionItem
import com.example.fyp.model.Student
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DetectionAdapter(
    private var list: ArrayList<DetectionItem>,
    var selectionMode: Boolean,
    private val onStudentSelect: (DetectionItem, Student, Boolean) -> Unit
) : RecyclerView.Adapter<DetectionAdapter.ViewHolder>() {

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        val txtActivity: TextView =
            itemView.findViewById(R.id.txtActivity)

        val txtLocation: TextView =
            itemView.findViewById(R.id.txtLocation)

        val txtSection: TextView =
            itemView.findViewById(R.id.txtSection)

        val studentContainer: LinearLayout =
            itemView.findViewById(R.id.studentContainer)

        val playerView: PlayerView =
            itemView.findViewById(R.id.playerView)

        val btnAddStudent: Button =
            itemView.findViewById(R.id.btnAddStudent)

        var player: ExoPlayer? = null
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_detection, parent, false)

        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        @SuppressLint("RecyclerView") position: Int
    ) {

        val item = list[position]

        holder.txtActivity.text =
            "Activity: ${item.detectedActivity ?: "-"}"

        holder.txtLocation.text =
            "Location: ${item.location ?: "-"}"

        val firstStudent = item.students?.firstOrNull()

        holder.txtSection.text =
            "Section: ${firstStudent?.section ?: "-"} | Semester: ${firstStudent?.semester ?: "-"}\nAccuracy: ${item.accuracy ?: 0.0}%"

        setupVideo(holder, item)
        setupStudents(holder, item)

        // =========================
        // ADD STUDENT BUTTON
        // =========================
        holder.btnAddStudent.setOnClickListener {

            val context = holder.itemView.context

            val dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_add_student, null)

            val etName =
                dialogView.findViewById<EditText>(R.id.etName)

            val etRegno =
                dialogView.findViewById<EditText>(R.id.etRegno)

            val etSection =
                dialogView.findViewById<EditText>(R.id.etSection)

            val etSemester =
                dialogView.findViewById<EditText>(R.id.etSemester)

            AlertDialog.Builder(context)
                .setTitle("Add Student")
                .setView(dialogView)

                .setPositiveButton("Add") { _, _ ->

                    val name =
                        etName.text.toString().trim()

                    val regno =
                        etRegno.text.toString().trim()

                    val section =
                        etSection.text.toString().trim()

                    val semester =
                        etSemester.text.toString().trim()

                    if (name.isEmpty() ||
                        regno.isEmpty() ||
                        section.isEmpty() ||
                        semester.isEmpty()
                    ) {

                        Toast.makeText(
                            context,
                            "Fill all fields",
                            Toast.LENGTH_SHORT
                        ).show()

                        return@setPositiveButton
                    }

                    val req = AddStudentRequest(
                        detection_id = item.detectionId ?: 0,
                        name = name,
                        regno = regno,
                        semester = semester,
                        section = section
                    )

                    ApiClient.apiService
                        .addStudentToDetection(req)

                        .enqueue(object : Callback<Map<String, Any>> {

                            override fun onResponse(
                                call: Call<Map<String, Any>>,
                                response: Response<Map<String, Any>>
                            ) {

                                if (response.isSuccessful) {

                                    // FIXED STUDENT OBJECT
                                    val newStudent = Student(
                                        studentName = name,
                                        registrationNumber = regno,
                                        aridno = regno,
                                        section = section,
                                        semester = semester
                                    )

                                    val updatedList =
                                        item.students?.toMutableList()
                                            ?: mutableListOf()

                                    updatedList.add(newStudent)

                                    item.students = updatedList

                                    notifyItemChanged(position)

                                    Toast.makeText(
                                        context,
                                        "Student Added Successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                } else {

                                    Toast.makeText(
                                        context,
                                        "Failed to Add Student",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }

                            override fun onFailure(
                                call: Call<Map<String, Any>>,
                                t: Throwable
                            ) {

                                Toast.makeText(
                                    context,
                                    t.message,
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        })
                }

                .setNegativeButton("Cancel", null)

                .show()
        }
    }

    // =========================
    // VIDEO
    // =========================
    private fun setupVideo(
        holder: ViewHolder,
        item: DetectionItem
    ) {

        val videoUrl = getPlayableVideoUrl(item)

        releasePlayer(holder)

        if (videoUrl.isNullOrEmpty()) {

            holder.playerView.visibility = View.GONE
            return
        }

        holder.playerView.visibility = View.VISIBLE
        holder.playerView.useController = true

        val context = holder.itemView.context

        val player = ExoPlayer.Builder(context).build()

        holder.player = player
        holder.playerView.player = player

        val mediaItem =
            MediaItem.fromUri(Uri.parse(videoUrl))

        player.setMediaItem(mediaItem)

        player.repeatMode = Player.REPEAT_MODE_OFF
        player.playWhenReady = false

        player.prepare()

        player.addListener(object : Player.Listener {

            override fun onPlayerError(
                error: PlaybackException
            ) {

                Toast.makeText(
                    context,
                    error.message,
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    // =========================
    // STUDENTS
    // =========================
    private fun setupStudents(
        holder: ViewHolder,
        item: DetectionItem
    ) {

        holder.studentContainer.removeAllViews()

        item.students?.forEach { student ->

            val row = LinearLayout(
                holder.itemView.context
            ).apply {

                orientation = LinearLayout.HORIZONTAL
            }

            val checkBox = CheckBox(
                holder.itemView.context
            ).apply {

                visibility =
                    if (selectionMode)
                        View.VISIBLE
                    else
                        View.GONE

                isChecked = student.isSelected
            }

            val textView = TextView(
                holder.itemView.context
            ).apply {

                text =
                    "${student.studentName} (${student.registrationNumber})"

                textSize = 15f
            }

            row.addView(checkBox)
            row.addView(textView)

            holder.studentContainer.addView(row)

            checkBox.setOnCheckedChangeListener(null)

            checkBox.setOnCheckedChangeListener { _, isChecked ->

                student.isSelected = isChecked

                onStudentSelect(
                    item,
                    student,
                    isChecked
                )
            }
        }
    }

    // =========================
    // VIDEO URL
    // =========================
    private fun getPlayableVideoUrl(
        item: DetectionItem
    ): String? {

        val rawUrl =
            item.videoUrl ?: item.videoPath ?: return null

        var cleanUrl = rawUrl
            .trim()
            .replace("\\", "/")

        cleanUrl = cleanUrl
            .replace(
                "http://127.0.0.1:5000/",
                ApiClient.BASE_URL
            )

            .replace(
                "http://localhost:5000/",
                ApiClient.BASE_URL
            )

        val finalUrl = when {

            cleanUrl.startsWith("http://") ||
                    cleanUrl.startsWith("https://") -> {

                cleanUrl
            }

            cleanUrl.startsWith("/") -> {

                ApiClient.BASE_URL
                    .removeSuffix("/") + cleanUrl
            }

            else -> {

                ApiClient.BASE_URL + cleanUrl
            }
        }

        return finalUrl.replace(" ", "%20")
    }

    // =========================
    // RELEASE PLAYER
    // =========================
    private fun releasePlayer(
        holder: ViewHolder
    ) {

        holder.playerView.player = null

        holder.player?.release()

        holder.player = null
    }

    override fun onViewRecycled(
        holder: ViewHolder
    ) {

        releasePlayer(holder)

        super.onViewRecycled(holder)
    }

    override fun getItemCount(): Int {
        return list.size
    }
}