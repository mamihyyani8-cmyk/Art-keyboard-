package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [SnippetEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun snippetDao(): SnippetDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "custom_keyboard_database"
                )
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        CoroutineScope(Dispatchers.IO).launch {
                            val dao = getDatabase(context).snippetDao()
                            dao.insertSnippet(
                                SnippetEntity(
                                    title = "✨ Aesthetic Bio",
                                    content = "✨ 𝕷𝖎𝖛𝖎𝖓𝖌 𝖒𝖞 𝖇𝖊𝖘𝖙 𝖑𝖎𝖋𝖊 ✨\n─── ⋆⋅☆⋅⋆ ───\n📍 𝓓𝓻𝓮𝓪𝓶𝓮𝓻 & 𝓒𝓻𝓮𝓪𝓽𝓸𝓻",
                                    category = "Social"
                                )
                            )
                            dao.insertSnippet(
                                SnippetEntity(
                                    title = "🎮 Gamer Tag",
                                    content = "⚡ 𝕹𝖎𝖌𝖍𝖙_𝕾𝖙𝖆𝖑𝖐𝖊𝖗 ⚡ [MVP] ★★★",
                                    category = "Gaming"
                                )
                            )
                            dao.insertSnippet(
                                SnippetEntity(
                                    title = "🌸 Cute Greeting",
                                    content = "Hii! (づ｡◕‿‿◕｡)づ Hope you have a wonderful day! 💖",
                                    category = "Greetings"
                                )
                            )
                            dao.insertSnippet(
                                SnippetEntity(
                                    title = "💼 Pro Signature",
                                    content = "Best regards,\n— 𝕵𝖔𝖍𝖓 𝕯𝖔𝖊 | 𝘚𝘰𝘧𝘵𝘸𝘢𝘳𝘦 𝘌𝘯𝘨𝘪𝘯𝘦𝘦𝘳",
                                    category = "Work"
                                )
                            )
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
