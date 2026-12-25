package ru.netology.repository;

import org.springframework.stereotype.Repository;
import ru.netology.model.Post;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;

// Stub
@Repository
public class PostRepository {
  private final List<Post> posts = Collections.synchronizedList(new LinkedList<>());

  public List<Post> all() {
    synchronized (posts) {
      List<Post> result = new LinkedList<>(posts);
      return result;
    }
  }

  public Optional<Post> getById(long id) {
    synchronized (posts){
        return posts.stream()
                .filter(post -> post.getId() == id)
                .findFirst();
    }
  }

  public Post save(Post post) {
    synchronized (posts) {
      posts.add(post);
    }
    return post;
  }

  public void removeById(long id) {
    synchronized (posts) {
      Optional<Post> post = getById(id);
      if(post.isPresent()){
        posts.remove(post.get());
      }
    }
  }
}
