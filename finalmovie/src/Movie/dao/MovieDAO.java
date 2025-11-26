/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package Movie.dao;

import java.util.List;

/**
 *
 * @author mi_khin_hanthar_soe
 */
public interface MovieDAO {
    public List <Movie> ShowAllMovie();
    public List <Director> ShowAllDirector();
    public List <Actor> ShowAllActor();
    public List <Genre> ShowAllGenre();
    public List <Title> ShowAllTitle();
    public boolean Update(Movie movie);
    public void Delete(int id);
    public List<Movie> searchMovies(String searchTerm, String attribute);
    public void InsertActor(Actor actor, Movie movie);
    public void InsertTitle(Title title, Movie movie);
    public void InsertDirector(Director director, Movie movie);
    public List<Movie> stringMatchMovies(List<Movie> list, String value, String attribute);
    public List<Movie> binarySearchMovies(List<Movie> list, String value, String attribute);
    public List<Movie> movieMatch(UCMovie ucMovie, List<Movie> allMovies);
    public List<Movie> movieMatchGenreYear(UCMovie ucMovie, List<Movie> allMovies);
    public List<Movie> getAllMovies();
}
