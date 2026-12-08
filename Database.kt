package in.hotelaries.menuassistant

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "menu_items", indices = [Index(value = ["name", "category"], unique = true)])
data class MenuItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val category: String,
    val price: Int,
    val aliases: String = "",
    val active: Boolean = true
)

@Dao
interface MenuDao {
    @Query("SELECT * FROM menu_items ORDER BY category, name") fun observeAll(): Flow<List<MenuItem>>
    @Query("SELECT COUNT(*) FROM menu_items") suspend fun count(): Int
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(item: MenuItem)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertAll(items: List<MenuItem>)
    @Delete suspend fun delete(item: MenuItem)
}
@Database(entities = [MenuItem::class], version = 1, exportSchema = false)
abstract class MenuDatabase : RoomDatabase() {
    abstract fun menuDao(): MenuDao
    companion object {
        @Volatile private var INSTANCE: MenuDatabase? = null
        fun get(context: Context): MenuDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, MenuDatabase::class.java, "aries-menu.db").build().also { INSTANCE = it }
        }
    }
}
class MenuRepository(private val dao: MenuDao) {
    val items = dao.observeAll()
    suspend fun save(item: MenuItem) = dao.upsert(item)
    suspend fun delete(item: MenuItem) = dao.delete(item)
    suspend fun seedIfEmpty() { if (dao.count() == 0) dao.insertAll(SeedData.items) }
}
