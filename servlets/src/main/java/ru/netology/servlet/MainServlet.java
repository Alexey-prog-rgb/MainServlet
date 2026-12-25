package ru.netology.servlet;

import ru.netology.controller.PostController;
import ru.netology.repository.PostRepository;
import ru.netology.service.PostService;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.Reader;
import java.util.concurrent.atomic.AtomicInteger;

public class MainServlet extends HttpServlet {
  public final static String METHOD_GET = "GET";
  public final static String METHOD_POST = "POST";
  public final static String METHOD_DELETE = "DELETE";
  public final static String REQUEST_PATH = "/api/posts";

  private final AtomicInteger idCounter = new AtomicInteger(0);

  private PostController controller;

  @Override
  public void init() {
    final var repository = new PostRepository();
    final var service = new PostService(repository);
    controller = new PostController(service);
  }

  @Override
  protected void service(HttpServletRequest req, HttpServletResponse resp) {
    // если деплоились в root context, то достаточно этого
    try {
      final var path = req.getRequestURI();
      final var method = req.getMethod();
      System.out.println("MainServlet->service: get request: " + method + " " + path);

      // primitive routing
      if (method.equals(METHOD_GET) && path.equals(REQUEST_PATH)) {
        controller.all(resp);
        System.out.println("MainServlet->service: print all posts");
        return;
      }

      if (method.equals(METHOD_GET) && path.matches(REQUEST_PATH + "/\\d+")) {
        String strId = path.substring(path.lastIndexOf("/") + 1);
        System.out.println("MainServlet->service: getting post by id = " + strId);
        try {
          var id = Long.parseLong(strId);
          controller.getById(id, resp);
          System.out.println("MainServlet->service: try to get post by id = " + strId + " - ok");
         return;
        }catch (NumberFormatException e) {
          System.out.println("MainServlet->service: bad id = "+ strId);
          resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
      }

      if (method.equals(METHOD_POST) && path.equals(REQUEST_PATH)) {
        try {
          Reader reader = req.getReader();
          controller.save(reader, 0, resp);
          System.out.println("MainServlet->service: new post");
        }catch(IOException e){
          resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
          resp.getWriter().write("Bad request");
          System.out.println("MainServlet->service: error in controller.save : "+ e);
        }catch (Exception e){
          System.out.println("MainServlet->service: error in controller.save: "+ e);
        }
        return;
      }

      if (method.equals(METHOD_POST) && path.matches(REQUEST_PATH + "/\\d+")) {
        try {
          var strId = path.substring(path.lastIndexOf("/") + 1);
          var id = Integer.parseInt(strId);
          Reader reader = req.getReader();
          if(id == 0){ // new post
            id = idCounter.incrementAndGet();
            controller.save(reader, id, resp);
            System.out.println("MainServlet->service: new post id = " + id);
          }else{ // update post
            controller.update(id, reader, resp);
          }
        }catch(IOException e){
          resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
          resp.getWriter().write("Bad request");
          System.out.println("MainServlet->service: error in controller.save : "+ e.getMessage());
        }catch (Exception e){
          System.out.println("MainServlet->service: error in controller.save: "+ e.getMessage());
        }
        return;
      }


      if (method.equals(METHOD_DELETE) && path.matches(REQUEST_PATH + "/\\d+")) {
        // easy way
        final var id = Long.parseLong(path.substring(path.lastIndexOf("/")));
        controller.removeById(id, resp);
        return;
      }

      //resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
      System.out.println("MainServlet->service: not found");
    } catch (Exception e) {
      e.printStackTrace();
      resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }
  }

}

