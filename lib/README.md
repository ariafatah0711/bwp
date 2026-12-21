# Library Dependencies (`lib/`)

Seluruh library eksternal `.jar` yang digunakan aplikasi (otomatis terbaca lewat `-cp "lib/*"`):

- **`postgresql-42.7.14.jar`** — Driver JDBC PostgreSQL resmi (https://jdbc.postgresql.org/download/).
- **`flatlaf-3.8.jar`** — Library open-source Java Swing Look & Feel modern (Apache 2.0, https://www.formdev.com/flatlaf/).

Di **IntelliJ IDEA**, tambahkan kedua file `.jar` ini (atau seluruh folder `lib/`) melalui **Project Structure → Modules → Dependencies**.
