/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Movie.dao;


import Movie.dao.Movie;
import java.awt.Component;
import java.sql.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JOptionPane;

/**
 *
 * @author mi_khin_hanthar_soe
 */
public class MovieDAOImp implements MovieDAO{
    
    String url="jdbc:sqlite:MoviePJ.db";
    Connection con = null;
    String sql;
    PreparedStatement pstat;
    ResultSet rs;
    
    @Override
    public List<Movie> ShowAllMovie() {
       List<Movie>mlist = new ArrayList<>();
        MovieDAOImp movie = new MovieDAOImp();
        mlist = movie.getAllMovies();
        return mlist;
    }
    @Override
    public List<Director> ShowAllDirector() {
         List<Director>dlist = new ArrayList<>();
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            sql = "SELECT * from Director;";
            pstat = con.prepareStatement(sql);
            rs = pstat.executeQuery();
            while(rs.next()){
                Director d = new Director();
                d.setDirector_id(rs.getInt("Director_id"));
                d.setDirector(rs.getString("Director"));
                dlist.add(d);
            }
          
        } catch (Exception e) {
           e.printStackTrace();
            return null;
        }
        return dlist;
    }

    @Override
    public List<Actor> ShowAllActor() {
        List<Actor>alist = new ArrayList<>();
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            sql = "SELECT * from Actor;";
            pstat = con.prepareStatement(sql);
            rs = pstat.executeQuery();
            while(rs.next()){
                Actor a = new Actor();
                a.setActor_id(rs.getInt("Actor_id"));
                a.setActor(rs.getString("Actor"));
                alist.add(a);
            }
          
        } catch (Exception e) {
           e.printStackTrace();
            return null;
        }
        return alist;
    }

    @Override
    public List<Genre> ShowAllGenre() {
         List<Genre>glist = new ArrayList<>();
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            sql = "SELECT * From Genre;";
            pstat = con.prepareStatement(sql);
            rs = pstat.executeQuery();
            while(rs.next()){
                Genre g = new Genre();
                g.setGenre_id(rs.getInt("Genre_id"));
                g.setGenre(rs.getString("Genre"));
                glist.add(g);
            }
          
        } catch (Exception e) {
           e.printStackTrace();
            return null;
        }
        return glist;
    }

    @Override
    public boolean Update(Movie movie) {
    Connection con = null;
    PreparedStatement pstat = null;
    try {
        Class.forName("org.sqlite.JDBC");
        con = DriverManager.getConnection(url);
        con.setAutoCommit(false);  // Start transaction

        String sql = "UPDATE Movies SET length=?, rating=? WHERE id = ?;";
        pstat = con.prepareStatement(sql);
        pstat.setInt(1, movie.getLength());
        pstat.setDouble(2, movie.getRating());
        pstat.setInt(3, movie.getId());
        pstat.executeUpdate();
       
        // Update other related tables
        UpdateTitle(movie.getId(), movie.getTitle(), con);
        UpdateActor(movie.getId(), movie.getActor(), con);
        UpdateDirector(movie.getId(), movie.getDirector(), con);
        UpdateGenre(movie.getId(), movie.getGenre(), con);
        UpdateYear(movie.getId(), movie.getYear(), con);

        con.commit();  // Commit transaction
        return true;  // Return true if the update is successful

    } catch (ClassNotFoundException | SQLException ex) {
        if (con != null) {
            try {
                con.rollback();  // Rollback transaction on error
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        
        // Display a pop-up warning message to the user
        JOptionPane.showMessageDialog(null, ex.getMessage(), "Warning", JOptionPane.WARNING_MESSAGE);
        return false;  // Return false if there was an error

    } finally {
        try {
            if (pstat != null) pstat.close();
            if (con != null) con.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
private void UpdateTitle(int id, String title, Connection con) throws SQLException {
    // Check if title_id exists
    String checkSql = "SELECT title_id FROM title WHERE title = ?;";
    try (PreparedStatement checkPstat = con.prepareStatement(checkSql)) {
        checkPstat.setString(1, title);
        try (ResultSet rs = checkPstat.executeQuery()) {
            if (rs.next()) {
                int titleId = rs.getInt("title_id");
                String updateSql = "UPDATE Movies SET title_id = ? WHERE id = ?;";
                try (PreparedStatement pstat = con.prepareStatement(updateSql)) {
                    pstat.setInt(1, titleId);
                    pstat.setInt(2, id);
                    pstat.executeUpdate();
                }
            } else {
                 throw new SQLException("Warning: Title '" + title + "' does not exist in the database.");
            }
        }
    }
}


private void UpdateActor(int id, String actor, Connection con) throws SQLException {
   String checkSql = "SELECT actor_id FROM actor WHERE actor = ?;";
    try (PreparedStatement checkPstat = con.prepareStatement(checkSql)) {
        checkPstat.setString(1, actor);
        try (ResultSet rs = checkPstat.executeQuery()) {
            if (rs.next()) {
                int actorId = rs.getInt("actor_id");
                String updateSql = "UPDATE Movies SET actor_id = ? WHERE id = ?;";
                try (PreparedStatement pstat = con.prepareStatement(updateSql)) {
                    pstat.setInt(1, actorId);
                    pstat.setInt(2, id);
                    pstat.executeUpdate();
                }
            } else {
                System.out.println("Warning: Actor '" + actor + "' does not exist in the database.");
            }
        }
    }
}

private void UpdateDirector(int id, String director, Connection con) throws SQLException {
    String checkSql = "SELECT director_id FROM director WHERE director = ?;";
    try (PreparedStatement checkPstat = con.prepareStatement(checkSql)) {
        checkPstat.setString(1, director);
        try (ResultSet rs = checkPstat.executeQuery()) {
            if (rs.next()) {
                int directorId = rs.getInt("director_id");
                String updateSql = "UPDATE Movies SET director_id = ? WHERE id = ?;";
                try (PreparedStatement pstat = con.prepareStatement(updateSql)) {
                    pstat.setInt(1, directorId);
                    pstat.setInt(2, id);
                    pstat.executeUpdate();
                }
            } else {
                System.out.println("Warning: Actor '" + director + "' does not exist in the database.");
            }
        }
    }
}

private void UpdateGenre(int id, String genre, Connection con) throws SQLException {
    String checkSql = "SELECT genre_id FROM genre WHERE genre = ?;";
    try (PreparedStatement checkPstat = con.prepareStatement(checkSql)) {
        checkPstat.setString(1, genre);
        try (ResultSet rs = checkPstat.executeQuery()) {
            if (rs.next()) {
                int genreId = rs.getInt("genre_id");
                String updateSql = "UPDATE Movies SET genre_id = ? WHERE id = ?;";
                try (PreparedStatement pstat = con.prepareStatement(updateSql)) {
                    pstat.setInt(1, genreId);
                    pstat.setInt(2, id);
                    pstat.executeUpdate();
                }
            } else {
                System.out.println("Warning: Actor '" + genre + "' does not exist in the database.");
            }
        }
    }
}

private void UpdateYear(int id, String year, Connection con) throws SQLException {
    String checkSql = "SELECT year_id FROM year WHERE year = ?;";
    try (PreparedStatement checkPstat = con.prepareStatement(checkSql)) {
        checkPstat.setString(1, year);
        try (ResultSet rs = checkPstat.executeQuery()) {
            if (rs.next()) {
                int yearId = rs.getInt("year_id");
                String updateSql = "UPDATE Movies SET year_id = ? WHERE id = ?;";
                try (PreparedStatement pstat = con.prepareStatement(updateSql)) {
                    pstat.setInt(1, yearId);
                    pstat.setInt(2, id);
                    pstat.executeUpdate();
                }
            } else {
                System.out.println("Warning: Actor '" + year + "' does not exist in the database.");
            }
        }
    }
}


// Implement similar methods for UpdateActor, UpdateDirector, UpdateGenre, and UpdateYear


    public void Delete(int id) {
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            sql = "delete from Movies where id =?;";
            pstat=con.prepareStatement(sql);
            pstat.setInt(1, id);
            pstat.executeUpdate();
            DeleteActor(id);
            DeleteDirector(id);
            DeleteGenre(id);
            DeleteTitle(id);
            DeleteYear(id);
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public List<Movie> searchMovies(String searchTerm, String attribute) {
    // Get all movies from the database
    List<Movie> allMovies = getAllMovies();
    
    // If the search is by genre, perform a binary search
    if (attribute.equals("genre")) {
        // Sort the list by genre
        allMovies.sort((m1, m2) -> m1.getGenre().compareToIgnoreCase(m2.getGenre()));
        // Perform binary search on the sorted list by genre
        return binarySearchMovies(allMovies, searchTerm, attribute);
    } 
    // For all other attributes, use string matching
    else if (attribute.equals("title") || attribute.equals("actor") || attribute.equals("director") || attribute.equals("year")) {
        return stringMatchMovies(allMovies, searchTerm, attribute);
    }
    
    // If attribute doesn't match any known category, return an empty list
    return new ArrayList<>();
}





    private void DeleteActor(int id) {
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            sql = "delete from Actor where actor_id =?;";
            pstat=con.prepareStatement(sql);
            pstat.setInt(1, id);
            pstat.executeUpdate();
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    private void DeleteDirector(int id) {
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            sql = "delete from Director where director_id =?;";
            pstat=con.prepareStatement(sql);
            pstat.setInt(1, id);
            pstat.executeUpdate();
            
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        }    
    }

    private void DeleteGenre(int id) {
       try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            sql = "delete from Genre where genre_id =?;";
            pstat=con.prepareStatement(sql);
            pstat.setInt(1, id);
            pstat.executeUpdate();
            
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        } 
    }

    private void DeleteTitle(int id) {
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            sql = "delete from Title where title_id =?;";
            pstat=con.prepareStatement(sql);
            pstat.setInt(1, id);
            pstat.executeUpdate();
            
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        }     }

    private void DeleteYear(int id) {
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            sql = "delete from Year where year_id =?;";
            pstat=con.prepareStatement(sql);
            pstat.setInt(1, id);
            pstat.executeUpdate();
            
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        } 
    }
     
   
    public void InsertMovie(Movie movie){
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            sql="Insert into Movies(id,length,rating,genre_id,year_id) values(?,?,?,?,?);";
            
            pstat=con.prepareStatement(sql);
            pstat.setInt(1, movie.getId());
            pstat.setInt(2, movie.getLength());
            pstat.setDouble(3, movie.getRating());
            pstat.setString(4, movie.getGenre());
            pstat.setString(5, movie.getYear());
            pstat.executeUpdate();
        } catch (ClassNotFoundException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        } catch (SQLException ex) {
            Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public void InsertActor(Actor actor, Movie movie){
    try {
        Class.forName("org.sqlite.JDBC");
        con = DriverManager.getConnection(url);
        
        // First, insert the actor
        sql = "Insert into Actor(actor_id, actor) values(?, ?);";
        pstat = con.prepareStatement(sql);
        pstat.setInt(1, actor.getActor_id());
        pstat.setString(2, actor.getActor());
        pstat.executeUpdate();

        // Then, update the Movies table with the actor_id
        sql = "Update Movies set actor_id = ? where id = ?;";
        pstat = con.prepareStatement(sql);
        pstat.setInt(1, actor.getActor_id());
        pstat.setInt(2, movie.getId());
        pstat.executeUpdate();

    } catch (ClassNotFoundException ex) {
        Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
    } catch (SQLException ex) {
        Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
    }
}

    public void InsertTitle(Title title, Movie movie){
        try {
        Class.forName("org.sqlite.JDBC");
        con = DriverManager.getConnection(url);
        
        // First, insert the actor
        sql = "Insert into Title(title_id, title) values(?, ?);";
        pstat = con.prepareStatement(sql);
        pstat.setInt(1, title.getTitle_id());
        pstat.setString(2, title.getTitle());
        pstat.executeUpdate();

        // Then, update the Movies table with the actor_id
        sql = "Update Movies set title_id = ? where id = ?;";
        pstat = con.prepareStatement(sql);
        pstat.setInt(1, title.getTitle_id());
        pstat.setInt(2, movie.getId());
        pstat.executeUpdate();

    } catch (ClassNotFoundException ex) {
        Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
    } catch (SQLException ex) {
        Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
    }
}
    public void InsertDirector(Director director,Movie movie){
        try {
        Class.forName("org.sqlite.JDBC");
        con = DriverManager.getConnection(url);
        
        // First, insert the actor
        sql = "Insert into Director(director_id, director) values(?, ?);";
        pstat = con.prepareStatement(sql);
        pstat.setInt(1, director.getDirector_id());
        pstat.setString(2, director.getDirector());
        pstat.executeUpdate();

        // Then, update the Movies table with the actor_id
        sql = "Update Movies set director_id = ? where id = ?;";
        pstat = con.prepareStatement(sql);
        pstat.setInt(1, director.getDirector_id());
        pstat.setInt(2, movie.getId());
        pstat.executeUpdate();

    } catch (ClassNotFoundException ex) {
        Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
    } catch (SQLException ex) {
        Logger.getLogger(MovieDAOImp.class.getName()).log(Level.SEVERE, null, ex);
    }
}

// Binary search method to find matching movie IDs based on genre, actor, or year
public List<Movie> binarySearchMovies(List<Movie> list, String value, String attribute) {
    int left = 0;
    int right = list.size() - 1;
    List<Movie> matchingMovies = new ArrayList<>();

    while (left <= right) {
        int mid = left + (right - left) / 2;
        Movie midMovie = list.get(mid);

        int compare = 0;
        if (attribute.equals("genre")) {
            compare = midMovie.getGenre().compareToIgnoreCase(value);
        }

        if (compare == 0) {
            matchingMovies.add(midMovie);

            // Continue checking left and right for multiple matches
            int temp = mid;
            while (--temp >= left && list.get(temp).getGenre().equalsIgnoreCase(value)) {
                matchingMovies.add(list.get(temp));
            }
            temp = mid;
            while (++temp <= right && list.get(temp).getGenre().equalsIgnoreCase(value)) {
                matchingMovies.add(list.get(temp));
            }
            break;
        } else if (compare < 0) {
            left = mid + 1;
        } else {
            right = mid - 1;
        }
    }
    return matchingMovies;
}


// Method to find a movie by its ID from the list of all movies

public Movie findMovieById(List<Movie> allMovies, int movieId) {
    for (Movie movie : allMovies) {
        if (movie.getId() == movieId) {
            return movie;
        }
    }
    return null;
}
public List<Movie> stringMatchMovies(List<Movie> list, String value, String attribute) {
    List<Movie> matchingMovies = new ArrayList<>();

    for (Movie movie : list) {
        String fieldToMatch = "";

        // Determine the attribute to match
        if (attribute.equals("title")) {
            fieldToMatch = movie.getTitle();
        } else if (attribute.equals("actor")) {
            fieldToMatch = movie.getActor();
        } else if (attribute.equals("director")) {
            fieldToMatch = movie.getDirector();
        } else if (attribute.equals("year")) {
            fieldToMatch = movie.getYear();
        }

        // If the field exactly equals the search term, add it to the result list
        if (fieldToMatch != null && fieldToMatch.contains(value)) {
            matchingMovies.add(movie);
        }
    }

    return matchingMovies;
}

// Movie matching method to find an exact match or fallback options
public List<Movie> movieMatch(UCMovie ucMovie, List<Movie> allMovies) {
    List<Movie> result = new ArrayList<>();

    // Sort by genre
    Collections.sort(allMovies, Comparator.comparing(Movie::getGenre));

    // Perform binary search for genre and string match for actor/year
    List<Movie> genreMatches = binarySearchMovies(allMovies, ucMovie.getGenre(), "genre");
    List<Movie> actorMatches = stringMatchMovies(allMovies, ucMovie.getActor(), "actor");
    List<Movie> yearMatches = stringMatchMovies(allMovies, ucMovie.getYear(), "year");

    // Step 1: Find the exact match where genre, actor, and year match the same movie
    for (Movie genreMatch : genreMatches) {
        if (actorMatches.contains(genreMatch) && yearMatches.contains(genreMatch)) {
            result.add(genreMatch);
        }
    }

    // Step 2: If no exact match, return based on actor
    if (result.isEmpty()) {
        result.addAll(actorMatches);
    }

    // Return matching results or empty list if no match found
    if (!result.isEmpty()) {
        return result;
    } else {
        System.out.println("No movie matched the search criteria.");
        return new ArrayList<>();
    }
}
    @Override
    public List<Movie> getAllMovies() {
        List<Movie> allMovies = new ArrayList<>();
    try {
        Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            System.out.println("Connection established successfully.");
            sql = "SELECT m.id, t.title, g.genre, a.actor, d.director, y.year, m.length, m.rating " +
      "FROM Movies m " +
      "JOIN Title t ON m.title_id = t.title_id " +
      "JOIN Genre g ON m.genre_id = g.genre_id " +
      "JOIN Actor a ON m.actor_id = a.actor_id " +
      "JOIN Director d ON m.director_id = d.director_id " +
      "JOIN Year y ON m.year_id = y.year_id;";
            pstat = con.prepareStatement(sql);
            rs = pstat.executeQuery();
            while(rs.next()){
                Movie m = new Movie();
                m.setId(rs.getInt("id"));
                m.setTitle(rs.getString("title"));
                m.setGenre(rs.getString("genre"));
                m.setActor(rs.getString("actor"));
                m.setDirector(rs.getString("director"));
                m.setYear(rs.getString("year"));
                m.setLength(rs.getInt("length"));
                m.setRating(rs.getDouble("rating"));
                allMovies.add(m);
            }
          
        } catch (ClassNotFoundException e) {
    System.err.println("JDBC Driver not found: " + e.getMessage());
} catch (SQLException e) {
    System.err.println("SQL error: " + e.getMessage()); // Capture SQL specific issues
    e.printStackTrace(); // Prints full stack trace
} catch (Exception e) {
    System.err.println("Error: " + e.getMessage());
    e.printStackTrace();
} finally {
    try {
        if (rs != null) rs.close();
        if (pstat != null) pstat.close();
        if (con != null) con.close();
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog((Component) this.getAllMovies(), "Error retrieving movies.");
    
    }
    return allMovies;
    }
    }
    
    @Override
public List<Movie> movieMatchGenreYear(UCMovie ucMovie, List<Movie> allMovies) {
    List<Movie> futureStorage = new ArrayList<>(); // For future reference

    // Sort by genre
    Collections.sort(allMovies, Comparator.comparing(Movie::getGenre));

    // Perform binary search for genre and string match for actor/year
    List<Movie> genreMatches = binarySearchMovies(allMovies, ucMovie.getGenre(), "genre");
    List<Movie> yearMatches = stringMatchMovies(allMovies, ucMovie.getYear(), "year");

    // Step 3: Store movies with the same genre and year for future use
    for (Movie genreMatch : genreMatches) {
        for (Movie yearMatch : yearMatches) {
            if (genreMatch.equals(yearMatch)) { // Same genre and year
                futureStorage.add(genreMatch); // Store for future reference
            }
        }
    }

    // Step 4: If no match for both genre and year, retrieve each genre and year
    if (futureStorage.isEmpty()) {
        futureStorage.addAll(genreMatches);
        futureStorage.addAll(yearMatches);
    }

    // Print out the stored movies for future use
    System.out.println("Movies stored for future use: " + futureStorage);

    // Return any matching results or indicate no match
    if (!futureStorage.isEmpty()) {
        return futureStorage;
    } else {
        System.out.println("No movie matched the search criteria.");
        return new ArrayList<>();
    }
}
    @Override
    public List<Title> ShowAllTitle() {
        List<Title>tlist = new ArrayList<>();
        try {
            Class.forName("org.sqlite.JDBC");
            con = DriverManager.getConnection(url);
            sql = "SELECT * From Title;";
            pstat = con.prepareStatement(sql);
            rs = pstat.executeQuery();
            while(rs.next()){
                Title t = new Title();
                t.setTitle_id(rs.getInt("Title_id"));
                t.setTitle(rs.getString("Title"));
                tlist.add(t);
            }
          
        } catch (Exception e) {
           e.printStackTrace();
            return null;
        }
        return tlist;
    }
}

