package bdbt.controller;

import bdbt.dao.CommentDao;
import bdbt.dao.PostDao;
import bdbt.model.Comment;
import bdbt.model.Post;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

/**
 * Handles post and comment pages and form submissions.
 * Uses the authenticated username for every owner-scoped operation.
 */
@Controller
public class PostController {

    private static final int MAX_CONTENT_LENGTH = 100;
    private static final int MAX_IMAGE_PATH_LENGTH = 300;

    private final PostDao postDao;
    private final CommentDao commentDao;

    /** Creates the controller with the DAOs used for posts and comments. */
    public PostController(PostDao postDao, CommentDao commentDao) {
        this.postDao = postDao;
        this.commentDao = commentDao;
    }

    /** Displays all posts and identifies which ones belong to the signed-in user. */
    @GetMapping("/posty")
    public String allPosts(Model model, Principal principal, Authentication authentication) {
        List<Post> posts = postDao.findAll();
        Set<Integer> ownedPostIds = posts.stream()
                .filter(post -> post.authorUsername().equals(principal.getName()))
                .map(Post::id)
                .collect(Collectors.toSet());

        model.addAttribute("posts", posts);
        model.addAttribute("ownedPostIds", ownedPostIds);
        model.addAttribute("isAdmin", hasAdminRole(authentication));
        return "all-posts";
    }

    /** Displays one post, its comments, and ownership information for the view. */
    @GetMapping("/posty/{postId}")
    public String postAndComments(@PathVariable int postId, Model model,
                                  Principal principal, Authentication authentication) {
        Post post = postDao.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        addPostDetailsToModel(post, model, principal.getName(), authentication);
        return "post-and-comments";
    }

    /** Opens an empty post form for creating a post. */
    @GetMapping("/posty/nowy")
    public String newPostForm(Model model) {
        model.addAttribute("content", "");
        model.addAttribute("imagePath", "");
        model.addAttribute("errors", List.of());
        model.addAttribute("editing", false);
        return "post-form";
    }

    /** Validates and creates a post for the authenticated user. */
    @PostMapping("/posty")
    public String createPost(@RequestParam(defaultValue = "") String content,
                             @RequestParam(required = false) String imagePath,
                             Principal principal, Model model,
                             RedirectAttributes redirect) {
        List<String> errors = validatePost(content, imagePath);
        if (!errors.isEmpty()) {
            addPostFormValues(model, null, content, imagePath, errors);
            return "post-form";
        }

        int inserted = postDao.create(content.trim(), cleanImagePath(imagePath), principal.getName());
        if (inserted != 1) {
            errors.add("Nie udało się dodać posta dla zalogowanego użytkownika.");
            addPostFormValues(model, null, content, imagePath, errors);
            return "post-form";
        }
        redirect.addFlashAttribute("komunikat", "Dodano post.");
        return "redirect:/posty";
    }

    /** Opens the edit form only for the owner of the selected post. */
    @GetMapping("/posty/{postId}/edytuj")
    public String editPostForm(@PathVariable int postId, Principal principal, Model model) {
        Post post = requireOwnedPost(postId, principal.getName());
        addPostFormValues(model, post.id(), post.content(), post.imagePath(), List.of());
        return "post-form";
    }

    /** Validates and updates a post only when it belongs to the authenticated user. */
    @PostMapping("/posty/{postId}/edytuj")
    public String editPost(@PathVariable int postId,
                           @RequestParam(defaultValue = "") String content,
                           @RequestParam(required = false) String imagePath,
                           Principal principal, Model model,
                           RedirectAttributes redirect) {
        requireOwnedPost(postId, principal.getName());
        List<String> errors = validatePost(content, imagePath);
        if (!errors.isEmpty()) {
            addPostFormValues(model, postId, content, imagePath, errors);
            return "post-form";
        }

        int updated = postDao.updateOwned(
                postId, principal.getName(), content.trim(), cleanImagePath(imagePath));
        if (updated != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        redirect.addFlashAttribute("komunikat", "Zaktualizowano post.");
        return "redirect:/posty/" + postId;
    }

    /** Deletes a post only if it belongs to the authenticated user. */
    @PostMapping("/posty/{postId}/usun")
    public String deleteOwnPost(@PathVariable int postId, Principal principal,
                                RedirectAttributes redirect) {
        if (postDao.deleteOwned(postId, principal.getName()) != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        redirect.addFlashAttribute("komunikat", "Usunięto post.");
        return "redirect:/posty";
    }

    /** Adds a comment to an existing post on behalf of the authenticated user. */
    @PostMapping("/posty/{postId}/komentarze")
    public String createComment(@PathVariable int postId,
                                @RequestParam(defaultValue = "") String content,
                                Principal principal, Model model,
                                Authentication authentication,
                                RedirectAttributes redirect) {
        Post post = postDao.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<String> errors = validateContent(content, "Treść komentarza");
        if (!errors.isEmpty()) {
            addPostDetailsToModel(post, model, principal.getName(), authentication);
            model.addAttribute("errors", errors);
            model.addAttribute("commentContent", content);
            return "post-and-comments";
        }

        if (commentDao.create(postId, content.trim(), principal.getName()) != 1) {
            redirect.addFlashAttribute("komunikat", "Nie udało się dodać komentarza.");
        } else {
            redirect.addFlashAttribute("komunikat", "Dodano komentarz.");
        }
        return "redirect:/posty/" + postId;
    }

    /** Loads an existing comment into the post view for editing by its author. */
    @GetMapping("/posty/{postId}/komentarze/{commentId}/edytuj")
    public String editCommentForm(@PathVariable int postId, @PathVariable int commentId,
                                  Principal principal, Model model,
                                  Authentication authentication) {
        Post post = postDao.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Comment comment = requireOwnedComment(postId, commentId, principal.getName());
        addPostDetailsToModel(post, model, principal.getName(), authentication);
        model.addAttribute("editingCommentId", comment.id());
        model.addAttribute("commentContent", comment.content());
        return "post-and-comments";
    }

    /** Validates and updates a comment only when it belongs to the authenticated user. */
    @PostMapping("/posty/{postId}/komentarze/{commentId}/edytuj")
    public String editComment(@PathVariable int postId, @PathVariable int commentId,
                              @RequestParam(defaultValue = "") String content,
                              Principal principal, Model model,
                              Authentication authentication,
                              RedirectAttributes redirect) {
        Post post = postDao.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        requireOwnedComment(postId, commentId, principal.getName());
        List<String> errors = validateContent(content, "Treść komentarza");
        if (!errors.isEmpty()) {
            addPostDetailsToModel(post, model, principal.getName(), authentication);
            model.addAttribute("editingCommentId", commentId);
            model.addAttribute("commentContent", content);
            model.addAttribute("errors", errors);
            return "post-and-comments";
        }

        if (commentDao.updateOwned(commentId, principal.getName(), content.trim()) != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        redirect.addFlashAttribute("komunikat", "Zaktualizowano komentarz.");
        return "redirect:/posty/" + postId;
    }

    /** Deletes a comment only if it belongs to the authenticated user. */
    @PostMapping("/posty/{postId}/komentarze/{commentId}/usun")
    public String deleteOwnComment(@PathVariable int postId, @PathVariable int commentId,
                                   Principal principal, RedirectAttributes redirect) {
        requireOwnedComment(postId, commentId, principal.getName());
        if (commentDao.deleteOwned(commentId, principal.getName()) != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        redirect.addFlashAttribute("komunikat", "Usunięto komentarz.");
        return "redirect:/posty/" + postId;
    }

    /**
     * Removes a post for administrator moderation.
     * TODO: SecurityConfig must restrict this route to ROLE_ADMIN before deployment.
     */
    @PostMapping("/admin/posty/{postId}/usun")
    public String moderatePost(@PathVariable int postId, RedirectAttributes redirect) {
        if (postDao.deleteById(postId) != 1) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        redirect.addFlashAttribute("komunikat", "Usunięto post.");
        return "redirect:/posty";
    }

    /**
     * Removes a comment for administrator moderation.
     * TODO: SecurityConfig must restrict this route to ROLE_ADMIN before deployment.
     */
    @PostMapping("/admin/komentarze/{commentId}/usun")
    public String moderateComment(@PathVariable int commentId,
                                  RedirectAttributes redirect) {
        if (commentDao.deleteById(commentId) != 1) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        redirect.addFlashAttribute("komunikat", "Usunięto komentarz.");
        return "redirect:/posty";
    }

    /** Adds a form's current values and validation errors to the model. */
    private void addPostFormValues(Model model, Integer postId, String content,
                                   String imagePath, List<String> errors) {
        model.addAttribute("postId", postId);
        model.addAttribute("content", content);
        model.addAttribute("imagePath", imagePath == null ? "" : imagePath);
        model.addAttribute("errors", errors);
        model.addAttribute("editing", postId != null);
    }

    /** Adds the post, comments, and ownership flags needed by the detail view. */
    private void addPostDetailsToModel(Post post, Model model, String username,
                                       Authentication authentication) {
        List<Comment> comments = commentDao.findByPostId(post.id());
        Set<Integer> ownedCommentIds = comments.stream()
                .filter(comment -> comment.authorUsername().equals(username))
                .map(Comment::id)
                .collect(Collectors.toSet());

        model.addAttribute("post", post);
        model.addAttribute("comments", comments);
        model.addAttribute("ownsPost", post.authorUsername().equals(username));
        model.addAttribute("ownedCommentIds", ownedCommentIds);
        model.addAttribute("isAdmin", hasAdminRole(authentication));
    }

    /** Loads a post and returns 403 when it belongs to another user. */
    private Post requireOwnedPost(int postId, String username) {
        Post post = postDao.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!post.authorUsername().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return post;
    }

    /** Loads a comment only if it belongs to the user and the specified post. */
    private Comment requireOwnedComment(int postId, int commentId, String username) {
        Comment comment = commentDao.findByIdAndAuthorUsername(commentId, username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        if (comment.postId() != postId) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return comment;
    }

    /** Checks content and optional image-path lengths against the database limits. */
    private List<String> validatePost(String content, String imagePath) {
        List<String> errors = validateContent(content, "Treść posta");
        if (imagePath != null && imagePath.trim().length() > MAX_IMAGE_PATH_LENGTH) {
            errors.add("Ścieżka zdjęcia może mieć maksymalnie 300 znaków.");
        }
        return errors;
    }

    /** Validates that text is nonblank and within the column's 100-character limit. */
    private List<String> validateContent(String content, String fieldName) {
        List<String> errors = new ArrayList<>();
        String normalizedContent = content.trim();
        if (normalizedContent.isEmpty()) {
            errors.add(fieldName + " jest wymagana.");
        } else if (normalizedContent.length() > MAX_CONTENT_LENGTH) {
            errors.add(fieldName + " może mieć maksymalnie 100 znaków.");
        }
        return errors;
    }

    /** Converts an empty optional image path to null for the database column. */
    private String cleanImagePath(String imagePath) {
        return imagePath == null || imagePath.isBlank() ? null : imagePath.trim();
    }

    /** Reports whether the current authentication has the administrator role. */
    private boolean hasAdminRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
