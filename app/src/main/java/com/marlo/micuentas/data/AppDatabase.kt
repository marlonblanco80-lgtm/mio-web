package com.marlo.micuentas.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Debt::class, MontoDeuda::class, Payment::class, Loan::class, LoanAmount::class, LoanPayment::class],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun debtDao(): DebtDao
    abstract fun montoDao(): MontoDao
    abstract fun paymentDao(): PaymentDao
    abstract fun loanDao(): LoanDao
    abstract fun loanAmountDao(): LoanAmountDao
    abstract fun loanPaymentDao(): LoanPaymentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("PRAGMA defer_foreign_keys = ON")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `montos_deuda` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `debtId` INTEGER NOT NULL,
                        `descripcion` TEXT NOT NULL,
                        `montoBase` REAL NOT NULL,
                        `interesPorcentaje` REAL NOT NULL,
                        FOREIGN KEY(`debtId`) REFERENCES `deudas`(`id`)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_montos_deuda_debtId` ON `montos_deuda` (`debtId`)"
                )

                db.execSQL(
                    """
                    INSERT INTO montos_deuda (debtId, descripcion, montoBase, interesPorcentaje)
                    SELECT id, COALESCE(concepto, ''), montoTotal, 0 FROM deudas
                    """
                )

                db.execSQL(
                    """
                    CREATE TABLE `deudas_nueva` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nombre` TEXT NOT NULL,
                        `fechaLimite` INTEGER,
                        `fechaCreacion` INTEGER NOT NULL
                    )
                    """
                )
                db.execSQL(
                    """
                    INSERT INTO deudas_nueva (id, nombre, fechaLimite, fechaCreacion)
                    SELECT id, nombre, fechaLimite, fechaCreacion FROM deudas
                    """
                )
                db.execSQL("DROP TABLE deudas")
                db.execSQL("ALTER TABLE deudas_nueva RENAME TO deudas")
            }
        }

        private val MIGRACION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `montos_deuda` ADD COLUMN `tipoInteres` TEXT NOT NULL DEFAULT '$TIPO_INTERES_PORCENTAJE'"
                )
                db.execSQL(
                    "ALTER TABLE `montos_deuda` ADD COLUMN `interesMonto` REAL NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE `montos_deuda` ADD COLUMN `cantidadCuotas` INTEGER"
                )
            }
        }

        private val MIGRACION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `deudas` ADD COLUMN `tipoInteres` TEXT NOT NULL DEFAULT '$TIPO_INTERES_PORCENTAJE'"
                )
                db.execSQL(
                    "ALTER TABLE `deudas` ADD COLUMN `interesPorcentaje` REAL NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE `deudas` ADD COLUMN `interesMonto` REAL NOT NULL DEFAULT 0"
                )
                db.execSQL(
                    "ALTER TABLE `deudas` ADD COLUMN `cantidadCuotas` INTEGER"
                )
                db.execSQL(
                    """
                    UPDATE deudas SET
                        tipoInteres = COALESCE(
                            (SELECT m.tipoInteres FROM montos_deuda m WHERE m.debtId = deudas.id ORDER BY m.id ASC LIMIT 1),
                            '$TIPO_INTERES_PORCENTAJE'
                        ),
                        interesPorcentaje = COALESCE(
                            (SELECT m.interesPorcentaje FROM montos_deuda m WHERE m.debtId = deudas.id ORDER BY m.id ASC LIMIT 1),
                            0
                        ),
                        interesMonto = COALESCE(
                            (SELECT m.interesMonto FROM montos_deuda m WHERE m.debtId = deudas.id ORDER BY m.id ASC LIMIT 1),
                            0
                        ),
                        cantidadCuotas = (
                            SELECT m.cantidadCuotas FROM montos_deuda m WHERE m.debtId = deudas.id ORDER BY m.id ASC LIMIT 1
                        )
                    """
                )

                db.execSQL("PRAGMA defer_foreign_keys = ON")
                db.execSQL(
                    """
                    CREATE TABLE `montos_deuda_nueva` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `debtId` INTEGER NOT NULL,
                        `descripcion` TEXT NOT NULL,
                        `montoBase` REAL NOT NULL,
                        FOREIGN KEY(`debtId`) REFERENCES `deudas`(`id`)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """
                )
                db.execSQL(
                    """
                    INSERT INTO montos_deuda_nueva (id, debtId, descripcion, montoBase)
                    SELECT id, debtId, descripcion, montoBase FROM montos_deuda
                    """
                )
                db.execSQL("DROP TABLE montos_deuda")
                db.execSQL("ALTER TABLE montos_deuda_nueva RENAME TO montos_deuda")
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_montos_deuda_debtId` ON `montos_deuda` (`debtId`)"
                )
            }
        }

        private val MIGRACION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `deudas` ADD COLUMN `fechaFinalizacion` INTEGER"
                )
                db.execSQL(
                    """
                    UPDATE deudas SET fechaFinalizacion = COALESCE(
                        (SELECT MAX(a.fecha) FROM abonos a WHERE a.debtId = deudas.id),
                        deudas.fechaCreacion
                    )
                    WHERE (SELECT COALESCE(SUM(a.monto), 0) FROM abonos a WHERE a.debtId = deudas.id)
                        >= (SELECT COALESCE(SUM(m.montoBase), 0) FROM montos_deuda m WHERE m.debtId = deudas.id)
                           + CASE WHEN deudas.tipoInteres = '$TIPO_INTERES_MONTO' THEN deudas.interesMonto
                                  ELSE (SELECT COALESCE(SUM(m.montoBase), 0) FROM montos_deuda m WHERE m.debtId = deudas.id)
                                       * deudas.interesPorcentaje / 100.0
                             END
                    """
                )
            }
        }

        private val MIGRACION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("PRAGMA defer_foreign_keys = ON")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `prestamos` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `nombre` TEXT NOT NULL,
                        `fechaLimite` INTEGER,
                        `tipoInteres` TEXT NOT NULL DEFAULT '$TIPO_INTERES_PORCENTAJE',
                        `interesPorcentaje` REAL NOT NULL DEFAULT 0,
                        `interesMonto` REAL NOT NULL DEFAULT 0,
                        `cantidadCuotas` INTEGER,
                        `fechaFinalizacion` INTEGER,
                        `fechaCreacion` INTEGER NOT NULL
                    )
                    """
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `montos_prestamo` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `loanId` INTEGER NOT NULL,
                        `descripcion` TEXT NOT NULL,
                        `montoBase` REAL NOT NULL,
                        FOREIGN KEY(`loanId`) REFERENCES `prestamos`(`id`)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_montos_prestamo_loanId` ON `montos_prestamo` (`loanId`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cobros` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `loanId` INTEGER NOT NULL,
                        `monto` REAL NOT NULL,
                        `fecha` INTEGER NOT NULL,
                        `nota` TEXT NOT NULL DEFAULT '',
                        FOREIGN KEY(`loanId`) REFERENCES `prestamos`(`id`)
                            ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_cobros_loanId` ON `cobros` (`loanId`)"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "micuentas.db"
                )
                    .addMigrations(MIGRACION_1_2, MIGRACION_2_3, MIGRACION_3_4, MIGRACION_4_5, MIGRACION_5_6)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
