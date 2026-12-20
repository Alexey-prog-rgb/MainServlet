package ru.netology.servlet;

import ru.netology.controller.PostController;
import ru.netology.repository.PostRepository;
import ru.netology.service.PostService;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class MainServlet extends HttpServlet {
  public final static String METHOD_GET = "GET";
  public final static String METHOD_POST = "POST";
  public final static String METHOD_DELETE = "DELETE";
  public final static String REQUEST_PATH = "/api/posts";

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

      System.out.println("MainServlet->service: get request: " + path + " " + method);

      // primitive routing
      if (method.equals(METHOD_GET) && path.equals(REQUEST_PATH)) {
        controller.all(resp);
        return;
      }

      if (method.equals(METHOD_GET) && path.matches(REQUEST_PATH + "/\\d+")) {
        // easy way
        String strId = path.substring(path.lastIndexOf("/") + 1);
        try{
          final var id = Long.parseLong(strId);
          controller.getById(id, resp);
          return;
        }catch (NumberFormatException e) {
          System.out.println("MainServlet->service: bad id = "+ strId);
          resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
      }
      if (method.equals(METHOD_POST) && path.equals(REQUEST_PATH)) {
        controller.save(req.getReader(), resp);
        return;
      }
      if (method.equals(METHOD_DELETE) && path.matches(REQUEST_PATH + "/\\d+")) {
        // easy way
        final var id = Long.parseLong(path.substring(path.lastIndexOf("/")));
        controller.removeById(id, resp);
        return;
      }

      resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
    } catch (Exception e) {
      e.printStackTrace();
      resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }
  }

}

