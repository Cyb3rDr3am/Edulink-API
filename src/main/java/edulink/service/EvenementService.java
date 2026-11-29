package edulink.service;

import edulink.model.entity.event.Evenement;
import edulink.model.entity.user.UserEdulink;
import edulink.model.response.MailsEvenementResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface EvenementService {
    public Evenement createEvenement(Evenement evenement,  List<Long> schoolClassesIds);
    public Evenement updateEvenement(Evenement evenement, Evenement oldEvenement);
    public Evenement getEvenement(long id, UserEdulink user);
    public Evenement getEvenementById(long id);
    public List<Evenement> getEvenementByDate(LocalDateTime beginDate, LocalDateTime endDate,UserEdulink user);
    public List<Evenement> getEvenementWithSearch(String search, UserEdulink user);
    public List<Evenement> getAllEvenements(UserEdulink user);
    public void deleteEvenement(long id);
    
    // Notifs
    public List<Evenement> getNewEvenementsByUser(Long idUser);
    public List<Evenement> getEvenementsByUserAndNoCommandesYet(Long idUser);
    public List<Evenement> getEvenementsByUserAndNoCommandesYetAndSellAlmostFinished(Long idUser);
}
