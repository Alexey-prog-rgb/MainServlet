package ru.netology.controller;

import com.google.gson.Gson;
import org.springframework.stereotype.Controller;
import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;
import ru.netology.service.PostService;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Reader;

@Controller
public class PostController {
  public static final String APPLICATION_JSON = "application/json";
  private final PostService service;
  private final static Gson gson = new Gson();

  public PostController(PostService service) {
    this.service = service;
  }

  public void all(HttpServletResponse response) throws IOException {
    response.setContentType(APPLICATION_JSON);
    final var data = service.all();
    response.getWriter().print(gson.toJson(data));
  }

  public void getById(long id, HttpServletResponse response) throws IOException {
    Post post = null;
    try{
      post = service.getById(id);
    }catch (NotFoundException e){
      post = null;
    }
    response.getWriter().print(gson.toJson(post));
  }

  public void save(Reader body, int id, HttpServletResponse response) throws IOException {
    System.out.println("PostController->save");
    response.setContentType(APPLICATION_JSON);
    final var post = gson.fromJson(body, Post.class);
    if (id != 0) {
      post.setId(id);
    }
    final var data = service.save(post);
    response.getWriter().print(gson.toJson(data));
  }

  public void removeById(long id, HttpServletResponse response) throws IOException {
     service.removeById(id);
     response.getWriter().print(gson.toJson(null));
  }

  public void update(int id, Reader body, HttpServletResponse response) throws IOException {
    Post post = null;
    try{
      post = service.getById(id);
    }catch (NotFoundException e){}

    if (post == null) {
      response.getWriter().print(gson.toJson(null));
      return;
    }

    Post newPost = gson.fromJson(body, Post.class);
    post.setContent(newPost.getContent());
    response.getWriter().print(gson.toJson(post));
  }
}
