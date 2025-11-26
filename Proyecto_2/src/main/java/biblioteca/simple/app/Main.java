package biblioteca.simple.app;

import biblioteca.simple.contratos.Prestable;
import biblioteca.simple.modelo.*;
import biblioteca.simple.servicios.Catalogo;
import biblioteca.simple.servicios.PersistenciaUsuarios;

import java.sql.SQLOutput;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class Main {


    private static final Catalogo catalogo = new Catalogo();
    private static final List<Usuario> usuarios =new ArrayList<>();
    private static final Scanner sc = new Scanner(System.in);


    public static void main(String[] args) {
        cargarDatos();
        menu();
    }

    private static void cargarDatos(){
        catalogo.alta(new Libro(1, "El Quijote", "1608", Formato.FISICO, "25225", "Cervantes"));
        catalogo.alta(new Libro(2, "El nombre del viento", "2007", Formato.FISICO, "9788401352836", "Patrick Rothfuss"));
        catalogo.alta(new Pelicula(3, "El Padrino", "1972", Formato.FISICO, "rancis Ford Coppola", 175));
        catalogo.alta(new Pelicula(4, "Parásitos", "2019", Formato.FISICO, "Bong Joon-ho", 132));
        catalogo.alta(new Videojuego(1, "The Witcher 3", "2015", Formato.DIGITAL, "PC", "Rol"));
        catalogo.alta(new Videojuego(2, "MArio Odyssey", "2017", Formato.FISICO, "Switch", "Aventura"));

        usuarios.add(new Usuario(1, "Juan"));
        usuarios.add(new Usuario(2, "María"));

    }

    private static void menu(){

        int op;

        do {

            System.out.println("\n=== Menú de Biblioteca ===");
            System.out.println("1. Listar");
            System.out.println("2. Crear usuario");
            System.out.println("3. Buscar por título");
            System.out.println("4. Buscar por año");
            System.out.println("5. Prestar Producto");
            System.out.println("6. Devolver Producto");
            System.out.println("7. Exportar Usuarios");
            System.out.println("8. Importar Usuarios");
            System.out.println("0. Salir");
            while(!sc.hasNextInt()) sc.next();
            op = sc.nextInt();

            sc.nextLine();

            switch (op){
                case 1 -> listar();
                case 2 -> crearUsuario();
                case 3 -> buscarPorTitulo();
                case 4 -> buscarPorAnio();
                case 5 -> prestar();
                case 6 -> devolver();
                case 7 -> exportarUsuarios();
                case 8 -> importarUsuarios();
                case 0 -> System.out.println("Sayonara!");
                default -> System.out.println("Opción no válida");
            }

        } while(op != 0);
    }

    private static void listar(){
        List<Producto> lista = catalogo.listar();

        if(lista.isEmpty()){
            System.out.println("Catálogo vacío");
            return;
        }

        System.out.println("== Lista de productos ==");

        for(Producto p : lista) System.out.println("- " + p);


    }

    private static void crearUsuario(){
        System.out.println("== Creacion de usuario ==");

        System.out.println("Introduce el id del usuario: ");
        int id = sc.nextInt();

        System.out.println("Introduce el nombre del usuario: ");
        String nombre = sc.nextLine();

        usuarios.add(new Usuario(id, nombre));

        System.out.println("Usuario creado correctamente");
    }

    private static void buscarPorTitulo(){
        System.out.println("== BUSCAR POR TITULO ==");
        System.out.println("Título (escribe parte del título): ");
        String t = sc.nextLine();
        catalogo.buscar(t).forEach(p -> System.out.println("- " + p));
    }

    private static void buscarPorAnio(){
        System.out.println("== BUSCAR POR AÑO ==");
        System.out.println("Año: ");
        int a = sc.nextInt();
        sc.nextLine();
        catalogo.buscar(a).forEach(p -> System.out.println("- " + p));
    }

    private static void listarUsuarios(){
        if (usuarios.isEmpty()) {
            System.out.println("No hay usuarios registrados");
            return;
        }
        System.out.println("== Lista usuarios ==");
        usuarios.forEach( u ->
                System.out.println("- Código : " + u.getId() + "| Nombre: " + u.getNombre() )
        );
    }

    private static Usuario getUsuarioPorCodigo(int id){
        return usuarios.stream()
                .filter(u -> u.getId() == id)
                .findFirst()
                .orElse(null);
    }

    private static void prestar(){
        System.out.println("== PRESTAR PRODUCTOS ==");

        // 1)mostrar productos disponibles
        List<Producto> disponibles = catalogo.listar().stream()
                .filter(p -> p instanceof Prestable pN && !pN.estaPrestado())
                .collect(Collectors.toList());

        if ( disponibles.isEmpty() ) {
            System.out.println("No hay productos para prestar");
            return;
        }

        System.out.println("- Productos Disponibles -");
        disponibles.forEach( p -> System.out.println("- ID: " + p.getId() + " | " + p));

        System.out.println("Escribe el id del producto: ");
        int id = sc.nextInt();
        sc.nextLine();

        Producto pEncontrado = disponibles.stream()
                .filter(p -> {
                    try {
                        return p.getId() == id;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                })

                .findFirst()
                .orElse(null);

        if (pEncontrado == null){
            System.out.println("El id no existe");
            return;
        }


        listarUsuarios();

        System.out.println("Ingresa código de usuario");

        int cUsuario = sc.nextInt();
        sc.nextLine();
        Usuario u1 = getUsuarioPorCodigo(cUsuario);

        if (u1 == null){
            System.out.println("Usuario no encontrado");
            System.out.println("¿Quieres crear el usuario?: (s/n)");
            String respuesta = sc.nextLine();

            if (respuesta.equalsIgnoreCase("s")) {
                System.out.println("Nombre del usuario: ");
                String nombre = sc.nextLine();
                u1 = new Usuario(cUsuario, nombre);
                usuarios.add(u1);
                System.out.println("Usuario creado correctamente");
            }else {
                System.out.println("Operacion cancelada");
                return;
            }
        }

        Prestable pPrestable = (Prestable) pEncontrado;
        pPrestable.prestar(u1);

    }


    public static void devolver(){
        System.out.println("== DEOVOLVER PRODUCTO ==");

        List<Producto> pPrestados = catalogo.listar().stream()
                .filter(p -> p instanceof Prestable pN && pN.estaPrestado())
                .collect(Collectors.toList());

        if ( pPrestados.isEmpty() ) {
            System.out.println("No hay productos para prestar");
            return;
        }

        System.out.println("- Productos Prestados -");
        pPrestados.forEach( p -> System.out.println("- ID: " + p.getId() + " | " + p));

        System.out.println("Escribe el id del producto: ");
        int id = sc.nextInt();
        sc.nextLine();

        Producto pEncontrado = pPrestados.stream()
                .filter(p -> {
                    try {
                        return p.getId() == id;
                    } catch (NumberFormatException e) {
                        return false;
                    }
                })

                .findFirst()
                .orElse(null);

        if (pEncontrado == null){
            System.out.println("El id no existe");
            return;
        }

        Prestable pE = (Prestable) pEncontrado;
        pE.devolver();
        System.out.println("Devuelto correctamente");
    }

    private static void exportarUsuarios() {
        try {
            PersistenciaUsuarios.exportar(usuarios);
            System.out.println("Usuarios exportados correctamente");
        }catch (Exception e){
            System.out.println("Error al exportar usuarios" + e.getMessage());
        }
    }

    private static void importarUsuarios() {
        try{

            List<Usuario> cargados = PersistenciaUsuarios.importar();
            usuarios.clear();
            usuarios.addAll(cargados);
            System.out.println("Usuarios cargados con éxito");
        }catch (Exception e){
            System.out.println("Error al importar usuarios: " + e.getMessage());
        }
    }
}