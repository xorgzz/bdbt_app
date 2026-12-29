package bdbt.controller;

import bdbt.dao.KomentarzDao;
import bdbt.dao.PostDao;
import bdbt.model.Komentarz;
import bdbt.model.Post;
import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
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
 * Handles post pages and comments; owner-scoped changes use the authenticated username.
 */
@Controller
public class PostController {

    private static final int MAX_CONTENT_LENGTH = 100;
    private static final int MAX_IMAGE_PATH_LENGTH = 300;

    private final PostDao postDao;
    private final KomentarzDao komentarzDao;

    public PostController(PostDao postDao, KomentarzDao komentarzDao) {
        this.postDao = postDao;
        this.komentarzDao = komentarzDao;
    }

    @GetMapping("/posty")
    public String allPosts(Model model, Principal principal, Authentication authentication) {
        List<Post> posts = postDao.findAll();
        Set<Integer> ownedPostIds = posts.stream()
                .filter(post -> Objects.equals(post.autorLogin(), principal.getName()))
                .map(Post::id)
                .collect(Collectors.toSet());

        model.addAttribute("posts", posts);
        model.addAttribute("ownedPostIds", ownedPostIds);
        model.addAttribute("isAdmin", hasAdminRole(authentication));
        return "posty";
    }

    @GetMapping("/posty/{postId}")
    public String postAndKomentarze(@PathVariable int postId, Model model,
                                  Principal principal, Authentication authentication) {
        Post post = postDao.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        addPostDetailsToModel(post, model, principal.getName(), authentication);
        return "post-i-komentarze";
    }

    @GetMapping("/posty/nowy")
    public String newPostForm(Model model) {
        model.addAttribute("tresc", "");
        model.addAttribute("sciezkaZdjecia", "");
        model.addAttribute("errors", List.of());
        model.addAttribute("editing", false);
        return "formularz-posta";
    }

    @PostMapping("/posty")
    public String createPost(@RequestParam(defaultValue = "") String tresc,
                             @RequestParam(required = false) String sciezkaZdjecia,
                             Principal principal, Model model,
                             RedirectAttributes redirect) {
        List<String> errors = validatePost(tresc, sciezkaZdjecia);
        if (!errors.isEmpty()) {
            addPostFormValues(model, null, tresc, sciezkaZdjecia, errors);
            return "formularz-posta";
        }

        int inserted = postDao.create(
                tresc.trim(), cleanImagePath(sciezkaZdjecia), principal.getName());
        if (inserted != 1) {
            errors.add("Nie udało się dodać posta dla zalogowanego użytkownika.");
            addPostFormValues(model, null, tresc, sciezkaZdjecia, errors);
            return "formularz-posta";
        }
        redirect.addFlashAttribute("komunikat", "Dodano post.");
        return "redirect:/posty";
    }

    @GetMapping("/posty/{postId}/edytuj")
    public String editPostForm(@PathVariable int postId, Principal principal, Model model) {
        Post post = requireOwnedPost(postId, principal.getName());
        addPostFormValues(model, post.id(), post.tresc(), post.sciezkaZdjecia(), List.of());
        return "formularz-posta";
    }

    @PostMapping("/posty/{postId}/edytuj")
    public String editPost(@PathVariable int postId,
                           @RequestParam(defaultValue = "") String tresc,
                           @RequestParam(required = false) String sciezkaZdjecia,
                           Principal principal, Model model,
                           RedirectAttributes redirect) {
        requireOwnedPost(postId, principal.getName());
        List<String> errors = validatePost(tresc, sciezkaZdjecia);
        if (!errors.isEmpty()) {
            addPostFormValues(model, postId, tresc, sciezkaZdjecia, errors);
            return "formularz-posta";
        }

        int updated = postDao.updateOwned(
                postId, principal.getName(), tresc.trim(), cleanImagePath(sciezkaZdjecia));
        if (updated != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        redirect.addFlashAttribute("komunikat", "Zaktualizowano post.");
        return "redirect:/posty/" + postId;
    }

    @PostMapping("/posty/{postId}/usun")
    public String deleteOwnPost(@PathVariable int postId, Principal principal,
                                RedirectAttributes redirect) {
        if (postDao.deleteOwned(postId, principal.getName()) != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        redirect.addFlashAttribute("komunikat", "Usunięto post.");
        return "redirect:/posty";
    }

    @PostMapping("/posty/{postId}/komentarze")
    public String createKomentarz(@PathVariable int postId,
                                @RequestParam(defaultValue = "") String tresc,
                                Principal principal, Model model,
                                Authentication authentication,
                                RedirectAttributes redirect) {
        Post post = postDao.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<String> errors = validateContent(tresc, "Treść komentarza");
        if (!errors.isEmpty()) {
            addPostDetailsToModel(post, model, principal.getName(), authentication);
            model.addAttribute("errors", errors);
            model.addAttribute("komentarzTresc", tresc);
            return "post-i-komentarze";
        }

        if (komentarzDao.create(postId, tresc.trim(), principal.getName()) != 1) {
            redirect.addFlashAttribute("komunikat", "Nie udało się dodać komentarza.");
        } else {
            redirect.addFlashAttribute("komunikat", "Dodano komentarz.");
        }
        return "redirect:/posty/" + postId;
    }

    @GetMapping("/posty/{postId}/komentarze/{komentarzId}/edytuj")
    public String editKomentarzForm(@PathVariable int postId, @PathVariable int komentarzId,
                                  Principal principal, Model model,
                                  Authentication authentication) {
        Post post = postDao.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        Komentarz komentarz = requireOwnedKomentarz(postId, komentarzId, principal.getName());
        addPostDetailsToModel(post, model, principal.getName(), authentication);
        model.addAttribute("editingKomentarzId", komentarz.id());
        model.addAttribute("komentarzTresc", komentarz.tresc());
        return "post-i-komentarze";
    }

    @PostMapping("/posty/{postId}/komentarze/{komentarzId}/edytuj")
    public String editKomentarz(@PathVariable int postId, @PathVariable int komentarzId,
                              @RequestParam(defaultValue = "") String tresc,
                              Principal principal, Model model,
                              Authentication authentication,
                              RedirectAttributes redirect) {
        Post post = postDao.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        requireOwnedKomentarz(postId, komentarzId, principal.getName());
        List<String> errors = validateContent(tresc, "Treść komentarza");
        if (!errors.isEmpty()) {
            addPostDetailsToModel(post, model, principal.getName(), authentication);
            model.addAttribute("editingKomentarzId", komentarzId);
            model.addAttribute("komentarzTresc", tresc);
            model.addAttribute("errors", errors);
            return "post-i-komentarze";
        }

        if (komentarzDao.updateOwned(komentarzId, principal.getName(), tresc.trim()) != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        redirect.addFlashAttribute("komunikat", "Zaktualizowano komentarz.");
        return "redirect:/posty/" + postId;
    }

    @PostMapping("/posty/{postId}/komentarze/{komentarzId}/usun")
    public String deleteOwnKomentarz(@PathVariable int postId, @PathVariable int komentarzId,
                                   Principal principal, RedirectAttributes redirect) {
        requireOwnedKomentarz(postId, komentarzId, principal.getName());
        if (komentarzDao.deleteOwned(komentarzId, principal.getName()) != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        redirect.addFlashAttribute("komunikat", "Usunięto komentarz.");
        return "redirect:/posty/" + postId;
    }

    /** Deletes a post without an ownership check; the route is restricted to administrators. */
    @PostMapping("/admin/posty/{postId}/usun")
    public String moderatePost(@PathVariable int postId, RedirectAttributes redirect) {
        if (postDao.deleteById(postId) != 1) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        redirect.addFlashAttribute("komunikat", "Usunięto post.");
        return "redirect:/posty";
    }

    /** Deletes a comment without an ownership check; the route is restricted to administrators. */
    @PostMapping("/admin/komentarze/{komentarzId}/usun")
    public String moderateKomentarz(@PathVariable int komentarzId,
                                  RedirectAttributes redirect) {
        if (komentarzDao.deleteById(komentarzId) != 1) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        redirect.addFlashAttribute("komunikat", "Usunięto komentarz.");
        return "redirect:/posty";
    }

    private void addPostFormValues(Model model, Integer postId, String tresc,
                                   String sciezkaZdjecia, List<String> errors) {
        model.addAttribute("postId", postId);
        model.addAttribute("tresc", tresc);
        model.addAttribute("sciezkaZdjecia", sciezkaZdjecia == null ? "" : sciezkaZdjecia);
        model.addAttribute("errors", errors);
        model.addAttribute("editing", postId != null);
    }

    private void addPostDetailsToModel(Post post, Model model, String username,
                                       Authentication authentication) {
        List<Komentarz> komentarze = komentarzDao.findByPostId(post.id());
        Set<Integer> ownedKomentarzIds = komentarze.stream()
                .filter(komentarz -> Objects.equals(komentarz.autorLogin(), username))
                .map(Komentarz::id)
                .collect(Collectors.toSet());

        model.addAttribute("post", post);
        model.addAttribute("komentarze", komentarze);
        model.addAttribute("ownsPost", Objects.equals(post.autorLogin(), username));
        model.addAttribute("ownedKomentarzIds", ownedKomentarzIds);
        model.addAttribute("isAdmin", hasAdminRole(authentication));
    }

    /**
     * Loads a post owned by the supplied user.
     *
     * @throws ResponseStatusException with 404 when the post is missing, or 403 when
     *         it belongs to another user
     */
    private Post requireOwnedPost(int postId, String username) {
        Post post = postDao.findById(postId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!Objects.equals(post.autorLogin(), username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return post;
    }

    /**
     * Loads a comment owned by the supplied user and attached to the supplied post.
     *
     * @throws ResponseStatusException with 403 when the comment is not owned by the
     *         user, or 404 when it belongs to a different post
     */
    private Komentarz requireOwnedKomentarz(int postId, int komentarzId, String username) {
        Komentarz komentarz = komentarzDao.findByIdAndAutorLogin(komentarzId, username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN));
        if (komentarz.postId() != postId) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return komentarz;
    }

    private List<String> validatePost(String tresc, String sciezkaZdjecia) {
        List<String> errors = validateContent(tresc, "Treść posta");
        if (sciezkaZdjecia != null && sciezkaZdjecia.trim().length() > MAX_IMAGE_PATH_LENGTH) {
            errors.add("Ścieżka zdjęcia może mieć maksymalnie 300 znaków.");
        }
        return errors;
    }

    private List<String> validateContent(String tresc, String fieldName) {
        List<String> errors = new ArrayList<>();
        String normalizedContent = tresc.trim();
        if (normalizedContent.isEmpty()) {
            errors.add(fieldName + " jest wymagana.");
        } else if (normalizedContent.length() > MAX_CONTENT_LENGTH) {
            errors.add(fieldName + " może mieć maksymalnie 100 znaków.");
        }
        return errors;
    }

    private String cleanImagePath(String sciezkaZdjecia) {
        return sciezkaZdjecia == null || sciezkaZdjecia.isBlank()
                ? null : sciezkaZdjecia.trim();
    }

    private boolean hasAdminRole(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }
}
