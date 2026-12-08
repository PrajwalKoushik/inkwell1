import com.tap.dao.*; import com.tap.dao.impl.*; import com.tap.model.*; import com.tap.util.*;
import java.util.*;
public class DaoSmoke {
  static int bad=0;
  static void check(String l, boolean ok, Object info){ if(!ok) bad++; System.out.println((ok?"PASS ":"FAIL ")+l+(ok?"":"  -> "+info)); }
  public static void main(String[] a) throws Exception {
    UserDAO users=new UserDAOImpl(); PostDAO posts=new PostDAOImpl(); CommentDAO comments=new CommentDAOImpl(); TagDAO tags=new TagDAOImpl(); ReactionDAO react=new ReactionDAOImpl();
    // users
    User priya=users.findByEmail("priya@demo.com");
    check("findByEmail + password hash verifies", priya!=null && PasswordUtil.verify("password123", priya.getPasswordHash()), priya);
    check("wrong password rejected", !PasswordUtil.verify("nope", priya.getPasswordHash()), "");
    User n=new User(); n.setName("Tester"); n.setEmail("t@x.com"); n.setPasswordHash(PasswordUtil.hash("secret123"));
    long nid=users.create(n); check("create user", nid>0, nid);
    try{ users.create(n); check("duplicate email rejected", false, "no exception"); }catch(DuplicateEmailException e){ check("duplicate email rejected", true, ""); }
    users.updateProfile(nid,"Tester 2","bio here","https://x.y/a.png"); check("updateProfile", users.findById(nid).getName().equals("Tester 2"), "");
    check("updateRole", users.updateRole(nid,"admin") && users.findById(nid).isAdmin(), "");
    check("count users = 5", users.count()==5, users.count());
    Page<User> ul=users.list(1,3); check("user list paging (3 of 5, 2 pages)", ul.getItems().size()==3 && ul.getPages()==2 && ul.getItems().get(0).getPostCount()>=0, ul.getPages());
    UserStats st=users.stats(priya.getId()); check("author stats 3 posts, 1 draft", st.getPosts()==3 && st.getDrafts()==1, st.getPosts()+"/"+st.getDrafts()+"/"+st.getComments()+"/"+st.getLikes());
    UserStats ss=users.siteStats(); check("site stats 5 users / 9 posts / 12 comments", ss.getUsers()==5&&ss.getPosts()==9&&ss.getComments()==12, ss.getUsers()+"/"+ss.getPosts()+"/"+ss.getComments());
    // lists
    Page<Post> pub=posts.listPublished(null,null,0,1,9);
    check("published list: 8 posts, newest first", pub.getTotal()==8 && pub.getItems().get(0).getTitle().contains("64 MB"), pub.getTotal());
    check("drafts are hidden from the public list", pub.getItems().stream().noneMatch(p->!p.isPublished()), "");
    check("tags attached to list items", pub.getItems().get(0).getTags().containsAll(List.of("java","performance","memory")), pub.getItems().get(0).getTags());
    check("list item has excerpt + read time + counters", !pub.getItems().get(0).getExcerpt().isEmpty() && pub.getItems().get(0).getReadMins()>=1 && pub.getItems().get(0).getCommentCount()==2, pub.getItems().get(0).getCommentCount());
    check("tag filter java = 3", posts.listPublished(null,"java",0,1,9).getTotal()==3, "");
    check("author filter priya = 3 published", posts.listPublished(null,null,priya.getId(),1,9).getTotal()==3, "");
    check("FULLTEXT word search 'hashmap' = 1", posts.listPublished("hashmap",null,0,1,9).getTotal()==1, posts.listPublished("hashmap",null,0,1,9).getTotal());
    check("FULLTEXT prefix 'jav' finds java posts", posts.listPublished("jav",null,0,1,9).getTotal()>=2, posts.listPublished("jav",null,0,1,9).getTotal());
    check("two words 'java log' narrows", posts.listPublished("java log",null,0,1,9).getTotal()>=1, posts.listPublished("java log",null,0,1,9).getTotal());
    check("short word falls back to LIKE ('ui')", posts.listPublished("ui",null,0,1,9).getTotal()>=1, posts.listPublished("ui",null,0,1,9).getTotal());
    check("no match = empty page", posts.listPublished("zzzzqq",null,0,1,9).isEmpty(), "");
    check("paging: size 3 page 2", posts.listPublished(null,null,0,2,3).getItems().size()==3 && posts.listPublished(null,null,0,3,3).getItems().size()==2, "");
    Page<Post> mine=posts.listByAuthor(priya.getId(),1,10); check("listByAuthor includes the draft (4)", mine.getTotal()==4 && mine.getItems().stream().anyMatch(p->!p.isPublished()), mine.getTotal());
    User admin=users.findByEmail("admin@demo.com");
    Page<Post> saved=posts.listBookmarked(admin.getId(),1,9); check("bookmarks for admin = 2", saved.getTotal()==2, saved.getTotal());
    check("admin listAll = 9 incl. draft", posts.listAll(1,20).getTotal()==9, "");
    check("top tags: java first with 3", tags.top(3).get(0).getName().equals("java") && tags.top(3).get(0).getCount()==3, tags.top(3).get(0).getName());
    // single post
    Post p1=posts.findById(1, users.findByEmail("arjun@demo.com").getId());
    check("findById full content + likes + comments", p1!=null && p1.getContent().length()>200 && p1.getLikes()==3 && p1.getCommentCount()==3, p1==null?null:p1.getLikes()+"/"+p1.getCommentCount());
    check("likedByMe true for a liker (arjun)", p1.isLikedByMe(), ""); check("bookmarked flag false for arjun", !p1.isBookmarked(), "");
    check("missing post -> null", posts.findById(9999,0)==null, "");
    int v0=p1.getViews(); posts.incrementViews(1); check("incrementViews", posts.findById(1,0).getViews()==v0+1, "");
    // create / update with tags + publish logic
    Post np=new Post(); np.setAuthorId(nid); np.setTitle("Smoke test post"); np.setContent("hello **world** from the smoke test"); np.setCoverUrl(""); np.setPublished(false);
    long pid=posts.create(np, List.of("smoke","java")); check("create draft with tags", pid>0 && posts.findById(pid,nid).getTags().equals(List.of("java","smoke")) && posts.findById(pid,nid).getPublishedAt()==null, "");
    check("draft not visible in public list", posts.listPublished("smoke",null,0,1,9).getTotal()==0, "");
    np.setId(pid); np.setPublished(true); np.setTitle("Smoke test post (published)"); posts.update(np, List.of("smoke"));
    Post after=posts.findById(pid,nid); check("publish sets published_at and replaces tags", after.isPublished() && after.getPublishedAt()!=null && after.getTags().equals(List.of("smoke")), after.getTags());
    check("now it is searchable (LIKE fallback or FULLTEXT)", posts.listPublished("smoke",null,0,1,9).getTotal()==1, posts.listPublished("smoke",null,0,1,9).getTotal());
    check("unused tag cleanup keeps tag 'smoke' only", tags.top(50).stream().anyMatch(t->t.getName().equals("smoke")), "");
    np.setPublished(false); posts.update(np, List.of("smoke")); check("unpublish clears published_at", posts.findById(pid,nid).getPublishedAt()==null && !posts.findById(pid,nid).isPublished(), "");
    np.setPublished(true); posts.update(np, List.of("smoke")); check("re-publish moves it to the top of the list", posts.listPublished(null,null,0,1,9).getItems().get(0).getId()==pid, "");
    // reactions
    react.like(pid, priya.getId()); react.like(pid, priya.getId()); check("like is idempotent (1)", posts.findById(pid,0).getLikes()==1, posts.findById(pid,0).getLikes());
    react.unlike(pid, priya.getId()); check("unlike", posts.findById(pid,0).getLikes()==0, "");
    react.bookmark(pid, priya.getId()); check("bookmark", posts.findById(pid,priya.getId()).isBookmarked(), ""); react.unbookmark(pid, priya.getId()); check("unbookmark", !posts.findById(pid,priya.getId()).isBookmarked(), "");
    // comments
    long c1=comments.add(pid, priya.getId(), 0, "top level"); long c2=comments.add(pid, nid, c1, "a reply"); long c3=comments.add(pid, priya.getId(), c2, "reply to reply");
    List<Comment> th=comments.threads(pid); check("threads: 1 top-level with 2 replies (reply-to-reply flattened)", th.size()==1 && th.get(0).getReplies().size()==2, th.size()+"/"+(th.isEmpty()?0:th.get(0).getReplies().size()));
    check("comment author + post author for permissions", comments.findById(c2).getPostAuthorId()==nid && comments.findById(c2).getAuthorName().equals("Tester 2"), "");
    try{ comments.add(1, priya.getId(), c1, "wrong post"); check("reply target on another post rejected", false, "no exception"); }catch(IllegalArgumentException e){ check("reply target on another post rejected", true, ""); }
    check("delete top-level removes its replies (cascade)", comments.delete(c1) && comments.threads(pid).isEmpty() && comments.findById(c3)==null, "");
    // cascade deletes
    check("delete post cascades + drops unused tags", posts.delete(pid) && posts.findById(pid,0)==null && tags.top(50).stream().noneMatch(t->t.getName().equals("smoke")), "");
    check("delete user", users.delete(nid) && users.findById(nid)==null && users.count()==4, "");
    System.out.println(bad==0?"ALL DAO CHECKS PASSED":bad+" FAILED"); System.exit(bad==0?0:1);
  }
}
