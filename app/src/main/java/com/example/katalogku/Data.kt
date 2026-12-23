package com.example.katalogku

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: Long,
    val description: String,
    val stock: Int,
    val category: String,
    val image: String
)

// Keranjang: ikut terhapus jika produknya dihapus
@Entity(
    tableName = "cart",
    foreignKeys = [ForeignKey(entity = Product::class, parentColumns = ["id"],
        childColumns = ["productId"], onDelete = ForeignKey.CASCADE)]
)
data class CartEntry(@PrimaryKey val productId: Int, val qty: Int)

data class CartLine(@Embedded val product: Product, val qty: Int)

@Dao
interface ShopDao {
    @Query("SELECT * FROM products ORDER BY name")
    fun products(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun find(id: Int): Product?

    @Upsert
    suspend fun save(product: Product)

    @Delete
    suspend fun delete(product: Product)

    @Query("SELECT products.*, cart.qty FROM cart JOIN products ON products.id = cart.productId")
    fun cart(): Flow<List<CartLine>>

    @Query("SELECT qty FROM cart WHERE productId = :id")
    suspend fun qtyOf(id: Int): Int?

    @Upsert
    suspend fun putCart(entry: CartEntry)

    @Query("DELETE FROM cart WHERE productId = :id")
    suspend fun removeCart(id: Int)

    @Query("DELETE FROM cart")
    suspend fun clearCart()

    // Jumlah di keranjang selalu antara 0 dan stok
    @Transaction
    suspend fun setQty(id: Int, qty: Int) {
        val stock = find(id)?.stock ?: return
        val valid = minOf(qty, stock)
        if (valid > 0) putCart(CartEntry(id, valid)) else removeCart(id)
    }

    @Transaction
    suspend fun addOne(id: Int) {
        setQty(id, (qtyOf(id) ?: 0) + 1)
    }

    @Query("UPDATE products SET stock = MAX(stock - (SELECT qty FROM cart WHERE productId = products.id), 0) WHERE id IN (SELECT productId FROM cart)")
    suspend fun reduceStock()

    @Transaction
    suspend fun checkout() {
        reduceStock()
        clearCart()
    }
}

@Database(entities = [Product::class, CartEntry::class], version = 1, exportSchema = false)
abstract class ShopDatabase : RoomDatabase() {
    abstract fun dao(): ShopDao

    companion object {
        @Volatile private var instance: ShopDatabase? = null

        fun get(context: Context): ShopDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, ShopDatabase::class.java, "katalogku.db")
                .addCallback(Seed)
                .build()
                .also { instance = it }
        }
    }

    // Data contoh, hanya diisi saat database pertama kali dibuat
    private object Seed : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            fun add(name: String, price: Long, desc: String, stock: Int, category: String, photo: String) =
                db.execSQL(
                    "INSERT INTO products (name, price, description, stock, category, image) VALUES (?,?,?,?,?,?)",
                    arrayOf<Any>(name, price, desc, stock, category, "https://images.unsplash.com/photo-$photo?w=400")
                )
            add("Laptop 14 inci", 8500000, "RAM 16 GB, SSD 512 GB.", 5, "Elektronik", "1496181133206-80ce9b88a853")
            add("Headphone", 450000, "Headphone nirkabel.", 12, "Elektronik", "1505740420928-5e560c06d30e")
            add("Sepatu Lari", 375000, "Ringan dan nyaman.", 8, "Fashion", "1542291026-7eec264c27ff")
            add("Kaos Polos", 75000, "Bahan katun.", 30, "Fashion", "1521572163474-6864f9cf17ab")
        }
    }
}
