import java.util.Scanner;
import java.time.LocalDate;
import java.time.ZoneId;

public class LaundryPOS {

    // =========================
    // KONFIGURASI (PIN USER)
    // =========================
    static final int PIN_KASIR = 1111;
    static final int PIN_ADMIN = 2222;
    static final int PIN_OWNER = 3333;

    // =========================
    // KAPASITAS ARRAY (BATAS DATA)
    // =========================
    static final int MAX_PRODUCTS = 100;
    static final int MAX_SALES = 1000;

    // =========================
    // MASTER PRODUK (ARRAY)
    // =========================
    static String[] productCode = new String[MAX_PRODUCTS];
    static String[] productName = new String[MAX_PRODUCTS];
    static int[] productPrice = new int[MAX_PRODUCTS];       // harga per unit (misal per Kg / per pcs)
    static int[] productSoldQty = new int[MAX_PRODUCTS];     // total qty terjual (untuk laporan Owner)

    static int productCount = 0; // jumlah produk aktif di array

    // =========================
    // DATA PENJUALAN (ARRAY)
    // =========================
    static String[] saleDate = new String[MAX_SALES]; // format: YYYY-MM-DD
    static int[] saleTotal = new int[MAX_SALES];
    static int saleCount = 0;

    // =========================
    // INPUT
    // =========================
    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        // Isi data awal biar bisa langsung dites
        seedInitialProducts();

        // LOOP MENU UTAMA (perulangan)
        while (true) {
            System.out.println("\n=====================================");
            System.out.println("     POS LAUNDRY UMKM (CONSOLE)      ");
            System.out.println("=====================================");
            System.out.println("1. Mode Kasir");
            System.out.println("2. Mode Admin");
            System.out.println("3. Mode Owner");
            System.out.println("0. Keluar");
            System.out.println("-------------------------------------");

            int choice = readInt("Pilih menu: ");

            // percabangan
            if (choice == 1) {
                if (authenticate(PIN_KASIR, "Kasir")) {
                    cashierMenu(); // jalur Kasir (tetap di dalam sampai keluar)
                }
            } else if (choice == 2) {
                if (authenticate(PIN_ADMIN, "Admin")) {
                    adminMenu(); // jalur Admin
                }
            } else if (choice == 3) {
                if (authenticate(PIN_OWNER, "Owner")) {
                    ownerMenu(); // jalur Owner
                }
            } else if (choice == 0) {
                System.out.println("Terima kasih! Program selesai.");
                break;
            } else {
                System.out.println("Pilihan tidak valid.");
            }
        }
    }

    // =========================
    // SEED DATA (METHOD)
    // =========================
    static void seedInitialProducts() {
        addProduct("SVC01", "Cuci Kering (Kg)", 7000);
        addProduct("SVC02", "Cuci Setrika (Kg)", 9000);
        addProduct("SVC03", "Setrika Saja (Kg)", 6000);
        addProduct("SVC04", "Karpet (m2)", 15000);
        addProduct("SVC05", "Bedcover (pcs)", 25000);
    }

    // =========================
    // AUTH (METHOD + percabangan + perulangan)
    // =========================
    static boolean authenticate(int correctPin, String roleName) {
        System.out.println("\n--- Login " + roleName + " ---");

        // kasih 3 kesempatan (perulangan)
        for (int attempt = 1; attempt <= 3; attempt++) {
            int pin = readInt("Masukkan PIN: ");

            // percabangan
            if (pin == correctPin) {
                System.out.println("Login berhasil sebagai " + roleName + ".");
                return true;
            } else {
                System.out.println("PIN salah. Percobaan " + attempt + "/3");
            }
        }

        System.out.println("Gagal login. Kembali ke menu utama.");
        return false;
    }

    // =========================
    // MENU KASIR (jalur terpisah)
    // =========================
    static void cashierMenu() {
        while (true) {
            System.out.println("\n========== MENU KASIR ==========");
            System.out.println("1. Transaksi Baru");
            System.out.println("2. Lihat Daftar Produk (urut nama)");
            System.out.println("0. Logout Kasir");
            System.out.println("--------------------------------");

            int choice = readInt("Pilih menu: ");

            if (choice == 1) {
                newTransaction();
            } else if (choice == 2) {
                sortProductsByNameSelectionSort(); // pengurutan (Selection Sort)
                displayProducts();
            } else if (choice == 0) {
                System.out.println("Logout Kasir...");
                break; // kembali ke menu utama
            } else {
                System.out.println("Pilihan tidak valid.");
            }
        }
    }

    // =========================
    // TRANSAKSI (Kasir)
    // - bisa lebih dari satu produk dalam satu transaksi
    // - gunakan perulangan + simpan ke array (cart)
    // =========================
    static void newTransaction() {
        if (productCount == 0) {
            System.out.println("Produk kosong. Hubungi Admin untuk menambah produk.");
            return;
        }

        // sebelum transaksi, urutkan produk supaya rapi (syarat: Selection Sort)
        sortProductsByNameSelectionSort();

        // ARRAY untuk menyimpan item transaksi (cart)
        int[] cartProductIndex = new int[MAX_PRODUCTS];
        int[] cartQty = new int[MAX_PRODUCTS];
        int cartCount = 0;

        System.out.println("\n--- TRANSAKSI BARU ---");
        displayProducts();

        // loop pemilihan barang sampai user stop
        while (true) {
            String code = readLine("Masukkan KODE produk (atau ketik X untuk selesai): ").trim();

            // percabangan: selesai memilih
            if (code.equalsIgnoreCase("X")) {
                break;
            }

            // pencarian produk (linear search)
            int idx = findProductByCode(code);

            if (idx == -1) {
                System.out.println("Kode tidak ditemukan. Coba lagi.");
                continue; // kembali ke awal loop
            }

            int qty = readInt("Masukkan jumlah (qty): ");
            if (qty <= 0) {
                System.out.println("Qty harus > 0.");
                continue;
            }

            // simpan ke array cart
            cartProductIndex[cartCount] = idx;
            cartQty[cartCount] = qty;
            cartCount++;

            // tanya lanjut atau tidak (percabangan)
            String again = readLine("Tambah produk lagi? (Y/N): ");
            if (again.equalsIgnoreCase("N")) {
                break;
            }
        }

        if (cartCount == 0) {
            System.out.println("Tidak ada item. Transaksi dibatalkan.");
            return;
        }

        // hitung total + tampilkan ringkasan
        int total = 0;
        System.out.println("\n--- RINGKASAN TRANSAKSI ---");
        System.out.printf("%-8s %-22s %-8s %-10s %-10s\n", "KODE", "NAMA", "QTY", "HARGA", "SUBTOTAL");

        for (int i = 0; i < cartCount; i++) {
            int pIdx = cartProductIndex[i];
            int qty = cartQty[i];
            int subtotal = qty * productPrice[pIdx];
            total += subtotal;

            System.out.printf("%-8s %-22s %-8d %-10d %-10d\n",
                    productCode[pIdx], productName[pIdx], qty, productPrice[pIdx], subtotal);
        }

        System.out.println("---------------------------------------------");
        System.out.println("TOTAL BAYAR: Rp " + total);

        int bayar = readInt("Uang bayar: Rp ");
        if (bayar < total) {
            System.out.println("Uang kurang. Transaksi dibatalkan (tidak disimpan).");
            return;
        }

        int kembalian = bayar - total;
        System.out.println("Kembalian: Rp " + kembalian);

        // simpan penjualan ke array sales
        recordSale(total);

        // update produk terjual (qty) untuk laporan Owner
        for (int i = 0; i < cartCount; i++) {
            int pIdx = cartProductIndex[i];
            productSoldQty[pIdx] += cartQty[i];
        }

        System.out.println("Transaksi berhasil disimpan.");
    }

    // simpan penjualan (tanggal + total) ke array
    static void recordSale(int total) {
        if (saleCount >= MAX_SALES) {
            System.out.println("WARNING: Data penjualan penuh. Penjualan tidak bisa disimpan.");
            return;
        }

        // bonus: pakai tanggal berdasarkan zona Asia/Jakarta
        LocalDate todayJakarta = LocalDate.now(ZoneId.of("Asia/Jakarta"));
        saleDate[saleCount] = todayJakarta.toString(); // YYYY-MM-DD
        saleTotal[saleCount] = total;
        saleCount++;
    }

    // =========================
    // MENU ADMIN (CRUD master produk)
    // =========================
    static void adminMenu() {
        while (true) {
            System.out.println("\n========== MENU ADMIN ==========");
            System.out.println("1. Tampilkan Produk (urut nama)");
            System.out.println("2. Tambah Produk");
            System.out.println("3. Ubah Produk (harus cari dulu)");
            System.out.println("4. Hapus Produk");
            System.out.println("0. Logout Admin");
            System.out.println("--------------------------------");

            int choice = readInt("Pilih menu: ");

            if (choice == 1) {
                sortProductsByNameSelectionSort(); // Selection Sort
                displayProducts();
            } else if (choice == 2) {
                adminAddProduct();
            } else if (choice == 3) {
                adminEditProduct();
            } else if (choice == 4) {
                adminDeleteProduct();
            } else if (choice == 0) {
                System.out.println("Logout Admin...");
                break;
            } else {
                System.out.println("Pilihan tidak valid.");
            }
        }
    }

    static void adminAddProduct() {
        System.out.println("\n--- TAMBAH PRODUK ---");
        if (productCount >= MAX_PRODUCTS) {
            System.out.println("Kapasitas produk penuh.");
            return;
        }

        String code = readLine("Kode produk: ").trim().toUpperCase();

        // validasi: kode tidak boleh duplikat
        if (findProductByCode(code) != -1) {
            System.out.println("Kode sudah ada. Gagal menambah.");
            return;
        }

        String name = readLine("Nama produk: ").trim();
        int price = readInt("Harga (Rp): ");

        if (price <= 0) {
            System.out.println("Harga harus > 0.");
            return;
        }

        addProduct(code, name, price);
        System.out.println("Produk berhasil ditambahkan.");
    }

    static void adminEditProduct() {
        System.out.println("\n--- UBAH PRODUK (Cari dulu) ---");
        if (productCount == 0) {
            System.out.println("Produk kosong.");
            return;
        }

        sortProductsByNameSelectionSort();
        displayProducts();

        String code = readLine("Masukkan kode produk yang mau diubah: ").trim().toUpperCase();

        // pencarian dulu (syarat)
        int idx = findProductByCode(code);
        if (idx == -1) {
            System.out.println("Produk tidak ditemukan.");
            return;
        }

        System.out.println("Ditemukan: " + productCode[idx] + " - " + productName[idx] + " (Rp " + productPrice[idx] + ")");

        String newName = readLine("Nama baru (kosongkan jika tidak diubah): ");
        String newPriceStr = readLine("Harga baru (kosongkan jika tidak diubah): ");

        // percabangan: jika input tidak kosong, lakukan perubahan
        if (!newName.trim().isEmpty()) {
            productName[idx] = newName.trim();
        }

        if (!newPriceStr.trim().isEmpty()) {
            try {
                int newPrice = Integer.parseInt(newPriceStr.trim());
                if (newPrice > 0) {
                    productPrice[idx] = newPrice;
                } else {
                    System.out.println("Harga tidak valid. Harga tidak diubah.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Format harga salah. Harga tidak diubah.");
            }
        }

        System.out.println("Selesai mengubah produk.");
    }

    static void adminDeleteProduct() {
        System.out.println("\n--- HAPUS PRODUK ---");
        if (productCount == 0) {
            System.out.println("Produk kosong.");
            return;
        }

        sortProductsByNameSelectionSort();
        displayProducts();

        String code = readLine("Masukkan kode produk yang mau dihapus: ").trim().toUpperCase();

        int idx = findProductByCode(code);
        if (idx == -1) {
            System.out.println("Produk tidak ditemukan.");
            return;
        }

        String confirm = readLine("Yakin hapus " + productName[idx] + "? (Y/N): ");
        if (!confirm.equalsIgnoreCase("Y")) {
            System.out.println("Batal hapus.");
            return;
        }

        // hapus dengan cara geser array ke kiri
        for (int i = idx; i < productCount - 1; i++) {
            productCode[i] = productCode[i + 1];
            productName[i] = productName[i + 1];
            productPrice[i] = productPrice[i + 1];
            productSoldQty[i] = productSoldQty[i + 1];
        }

        // kosongkan slot terakhir (rapi)
        productCode[productCount - 1] = null;
        productName[productCount - 1] = null;
        productPrice[productCount - 1] = 0;
        productSoldQty[productCount - 1] = 0;

        productCount--;

        System.out.println("Produk berhasil dihapus.");
    }

    // =========================
    // MENU OWNER (Laporan)
    // - total pemasukan
    // - top 5 produk terlaris (pakai sorting)
    // - bonus: laporan harian 7 hari terakhir
    // =========================
    static void ownerMenu() {
        while (true) {
            System.out.println("\n========== MENU OWNER ==========");
            System.out.println("1. Lihat Total Pemasukan");
            System.out.println("2. Lihat Top 5 Produk Terlaris (Selection Sort)");
            System.out.println("3. Laporan Harian 7 Hari Terakhir (Bonus)");
            System.out.println("0. Logout Owner");
            System.out.println("--------------------------------");

            int choice = readInt("Pilih menu: ");

            if (choice == 1) {
                showTotalRevenue();
            } else if (choice == 2) {
                showTop5BestSellers();
            } else if (choice == 3) {
                showDailyRevenueLast7Days();
            } else if (choice == 0) {
                System.out.println("Logout Owner...");
                break;
            } else {
                System.out.println("Pilihan tidak valid.");
            }
        }
    }

    static void showTotalRevenue() {
        int total = 0;
        for (int i = 0; i < saleCount; i++) {
            total += saleTotal[i];
        }
        System.out.println("\nTotal pemasukan dari semua penjualan: Rp " + total);
        System.out.println("Jumlah transaksi tersimpan: " + saleCount);
    }

    static void showTop5BestSellers() {
        if (productCount == 0) {
            System.out.println("Produk kosong.");
            return;
        }

        // Buat array index untuk diurutkan berdasarkan productSoldQty (tidak mengubah master)
        int[] idx = new int[productCount];
        for (int i = 0; i < productCount; i++) {
            idx[i] = i;
        }

        // Selection Sort khusus: urut DESC berdasarkan sold qty
        selectionSortIndexBySoldQtyDesc(idx, productSoldQty, productCount);

        System.out.println("\n--- TOP 5 PRODUK TERLARIS ---");
        System.out.printf("%-4s %-8s %-22s %-10s\n", "NO", "KODE", "NAMA", "TERJUAL");

        int limit = Math.min(5, productCount);
        for (int rank = 0; rank < limit; rank++) {
            int pIdx = idx[rank];
            System.out.printf("%-4d %-8s %-22s %-10d\n",
                    (rank + 1), productCode[pIdx], productName[pIdx], productSoldQty[pIdx]);
        }
    }

    static void showDailyRevenueLast7Days() {
        // Kalau belum ada penjualan, tetap tampilkan 0
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Jakarta"));

        String[] dates = new String[7];
        int[] revenues = new int[7];

        // isi tanggal 7 hari terakhir
        for (int i = 0; i < 7; i++) {
            dates[i] = today.minusDays(i).toString();
            revenues[i] = 0;
        }

        // hitung pemasukan per hari dari data sales
        for (int s = 0; s < saleCount; s++) {
            for (int d = 0; d < 7; d++) {
                if (saleDate[s].equals(dates[d])) {
                    revenues[d] += saleTotal[s];
                }
            }
        }

        System.out.println("\n--- LAPORAN HARIAN (7 HARI TERAKHIR) ---");
        System.out.printf("%-12s %-12s\n", "TANGGAL", "PEMASUKAN");
        for (int i = 6; i >= 0; i--) {
            // tampilkan dari yang paling lama -> terbaru
            System.out.printf("%-12s Rp %-12d\n", dates[i], revenues[i]);
        }
    }

    // =========================
    // METHOD: Tambah Produk ke Array Master
    // =========================
    static void addProduct(String code, String name, int price) {
        if (productCount >= MAX_PRODUCTS) return;

        productCode[productCount] = code;
        productName[productCount] = name;
        productPrice[productCount] = price;
        productSoldQty[productCount] = 0;
        productCount++;
    }

    // =========================
    // METHOD: Tampilkan Produk
    // =========================
    static void displayProducts() {
        if (productCount == 0) {
            System.out.println("Tidak ada produk.");
            return;
        }

        System.out.println("\n--- DAFTAR PRODUK ---");
        System.out.printf("%-8s %-22s %-10s %-10s\n", "KODE", "NAMA", "HARGA", "TERJUAL");
        for (int i = 0; i < productCount; i++) {
            System.out.printf("%-8s %-22s Rp %-8d %-10d\n",
                    productCode[i], productName[i], productPrice[i], productSoldQty[i]);
        }
    }

    // =========================
    // PENCARIAN (Linear Search)
    // =========================
    static int findProductByCode(String code) {
        for (int i = 0; i < productCount; i++) {
            if (productCode[i].equalsIgnoreCase(code)) {
                return i;
            }
        }
        return -1;
    }

    // =========================
    // PENGURUTAN (Selection Sort) - untuk Produk (urut nama ASC)
    // Syarat: method khusus menerapkan Selection Sort
    // =========================
    static void sortProductsByNameSelectionSort() {
        // Selection Sort: cari elemen minimum, tukar
        for (int i = 0; i < productCount - 1; i++) {
            int minIdx = i;

            for (int j = i + 1; j < productCount; j++) {
                // bandingkan nama produk
                if (productName[j].compareToIgnoreCase(productName[minIdx]) < 0) {
                    minIdx = j;
                }
            }

            // tukar data paralel array jika perlu
            if (minIdx != i) {
                swapProducts(i, minIdx);
            }
        }
    }

    // swap untuk paralel array produk
    static void swapProducts(int a, int b) {
        String tmpCode = productCode[a];
        productCode[a] = productCode[b];
        productCode[b] = tmpCode;

        String tmpName = productName[a];
        productName[a] = productName[b];
        productName[b] = tmpName;

        int tmpPrice = productPrice[a];
        productPrice[a] = productPrice[b];
        productPrice[b] = tmpPrice;

        int tmpSold = productSoldQty[a];
        productSoldQty[a] = productSoldQty[b];
        productSoldQty[b] = tmpSold;
    }

    // =========================
    // Selection Sort untuk Owner: urut index berdasarkan soldQty DESC
    // (pakai parameter/argumen = nilai plus)
    // =========================
    static void selectionSortIndexBySoldQtyDesc(int[] indexArr, int[] soldQtyArr, int n) {
        for (int i = 0; i < n - 1; i++) {
            int maxPos = i;

            for (int j = i + 1; j < n; j++) {
                int idxJ = indexArr[j];
                int idxMax = indexArr[maxPos];

                // DESC: yang soldQty lebih besar dipilih sebagai "max"
                if (soldQtyArr[idxJ] > soldQtyArr[idxMax]) {
                    maxPos = j;
                }
            }

            // tukar posisi index
            if (maxPos != i) {
                int tmp = indexArr[i];
                indexArr[i] = indexArr[maxPos];
                indexArr[maxPos] = tmp;
            }
        }
    }

    // =========================
    // INPUT HELPER (perulangan untuk validasi)
    // =========================
    static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = sc.nextLine();
            try {
                return Integer.parseInt(s.trim());
            } catch (NumberFormatException e) {
                System.out.println("Input harus angka. Coba lagi.");
            }
        }
    }

    static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine();
    }
}
