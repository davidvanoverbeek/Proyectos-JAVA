package biblioteca.simple.modelo;

import biblioteca.simple.contratos.Prestable;

public class Videojuego extends Producto implements Prestable {

    // Creamos las variables de Videojuego y las bloqueamos para que no se modifiquen siendo de solo uso de esta clase.
    private String plataforma;
    private String genero;
    private boolean prestado;
    private Usuario prestadoA;

    // Creamos los constructores, 1º con ID para la BBDD y el 2º por si ya tiene un ID anterior.
    public Videojuego(int id, String titulo, String anho, Formato formato, String plataforma, String genero) {
        super(id, titulo, anho, formato);
        this.plataforma = plataforma;
        this.genero = genero;
    }

    public Videojuego(String titulo, String anho, Formato formato, String plataforma, String genero) {
        super(titulo, anho, formato);
        this.plataforma = plataforma;
        this.genero = genero;
    }

    // Aplicamos lo Getter de las variables.
    public String getGenero() {
        return genero;
    }

    public String getPlataforma() {
        return plataforma;
    }

    // Llamamos a la funcion y la sobreescribimos con los datos de esta clase donde se declarara si se ha prestado.
    @Override public void prestar(Usuario u) {
        if (prestado) throw new IllegalStateException("Ya prestado");
        this.prestado = true;
        this.prestadoA = u;
    }

    // Llamamos a la funcion y la sobreescribimos con los datos de esta clase donde si se ha prestado, se quitara prestado.
    @Override public void devolver() {
        this.prestado = false;
        this.prestadoA = null;
    }

    // Llamamos a funcion y  la sobreescribimos donde devolvera si se ha prestado.
    @Override public boolean estaPrestado() {return prestado;}

    // Aplicamos el toString y lo sobreescribimos.
    @Override
    public String toString() {
        return "Videojuego{" +
                "plataforma='" + plataforma + '\'' +
                ", genero='" + genero + '\'' +
                ", id=" + id +
                ", anho='" + anho + '\'' +
                ", titulo='" + titulo + '\'' +
                ", formato=" + formato +
                '}';
    }
}
