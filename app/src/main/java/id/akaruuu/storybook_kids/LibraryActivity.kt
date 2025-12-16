package id.akaruuu.storybook_kids

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.IOException

class LibraryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_library)

        val rvStories = findViewById<RecyclerView>(R.id.rvStories)
        val stories = getStoriesFromAssets(this)

        rvStories.layoutManager = LinearLayoutManager(this)
        rvStories.adapter = StoryAdapter(this, stories) { selectedStory ->
            val intent = Intent(this, ReaderActivity::class.java)
            intent.putExtra("EXTRA_STORY", selectedStory)
            startActivity(intent)
        }
    }

    private fun getStoriesFromAssets(context: Context): List<Story> {
        val jsonString: String
        try {
            jsonString = context.assets.open("stories.json").bufferedReader().use { it.readText() }
        } catch (ioException: IOException) {
            ioException.printStackTrace()
            return emptyList()
        }
        val listStoryType = object : TypeToken<List<Story>>() {}.type
        return Gson().fromJson(jsonString, listStoryType)
    }
}

class StoryAdapter(
    private val context: Context,
    private val stories: List<Story>,
    private val onClick: (Story) -> Unit
) : RecyclerView.Adapter<StoryAdapter.StoryViewHolder>() {

    class StoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTitle)
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        val tvDesc: TextView = view.findViewById(R.id.tvDesc)
        val imgCover: ImageView = view.findViewById(R.id.imgCover) // Ganti tvIcon
        val card: CardView = view.findViewById(R.id.cardStory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_story, parent, false)
        return StoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: StoryViewHolder, position: Int) {
        val story = stories[position]
        holder.tvTitle.text = story.title
        holder.tvCategory.text = story.category
        holder.tvDesc.text = story.desc

        // Load Image from Assets (images/filename)
        try {
            val ims = context.assets.open("images/${story.coverImage}")
            val d = BitmapFactory.decodeStream(ims)
            holder.imgCover.setImageBitmap(d)
            ims.close()
        } catch (e: IOException) {
            e.printStackTrace()
            // Gambar gagal load, biarkan default icon
        }

        holder.itemView.setOnClickListener { onClick(story) }
    }

    override fun getItemCount() = stories.size
}