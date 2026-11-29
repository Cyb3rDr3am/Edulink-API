package edulink.service.implementation;

import edulink.configuration.ApplicationConfiguration;
import edulink.model.entity.sell.PanierItem;
import edulink.model.entity.user.UserEdulink;
import edulink.model.response.PanierPriceResponse;
import edulink.service.CommandeService;
import edulink.service.ReductionService;
import io.quarkus.logging.Log;
import io.vertx.ext.web.handler.HttpException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;

import java.net.HttpURLConnection;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;

@ApplicationScoped
public class ReductionServiceImpl implements ReductionService {

    @Inject
    private UserService userService;
    @Inject
    private ApplicationConfiguration applicationConfiguration;
    @Inject
    private EntityManager entityManager;

    private final Random random = new Random();

    /***
     * Fonction qui permet de lancer la roulette pour un user (savoir si oui ou non il aura un bon sur sa
     * prochaine commande)
     * On s'appuie sur le fait
     * - que le user n'a pas déjà un bon de commande
     * - que le user n'a pas déjà fait lancer la roulette selon les x derniers jours
     * - que le user a plus de chance de gagner son bon s'il a déjà fait au moins une commande PAYE les 3 derniers mois
     * 
     * @param idUser : Long
     * @return Boolean
     */

    @Override
    @Transactional
    public Boolean spinRouletteReduction(Long idUser) {
        UserEdulink userEdulink = userService.getUserById(idUser);
        if (userEdulink.getHasReductionOnNextCommand() == null) {
            userEdulink.setHasReductionOnNextCommand(false);
            entityManager.merge(userEdulink);
        }
        if (userEdulink.getHasReductionOnNextCommand()) {
            throw new HttpException(HttpURLConnection.HTTP_CONFLICT, "User with id " + idUser + " has already a voucher for the next command");
        }
        LocalDateTime lastTimeSpinning = userEdulink.getLastTimeSpinReduction();
        LocalDateTime now = LocalDateTime.now();
        if (lastTimeSpinning != null
                && Duration.between(lastTimeSpinning, now).toDays() 
                    < applicationConfiguration.getCommandDaysIntervalsStartSpinRoulette()) {
            throw new HttpException(429, "User with id " + idUser + " must wait to start another spin");
        }

        LocalDateTime threeMonthsBefore = LocalDateTime.now().minusMonths(3);

        long nbCommandsLastThreeMonths = entityManager.createQuery("SELECT COUNT(c) FROM Commande c " +
                "WHERE c.user.id = :idUser AND :threeMonthsBefore <= :threeMonthsBefore AND c.paid = true",
                Long.class)
            .setParameter("idUser", idUser)
            .setParameter("threeMonthsBefore", threeMonthsBefore)
            .getSingleResult();
        
        double chanceWinningVoucher = nbCommandsLastThreeMonths == 0 ?
            applicationConfiguration.getCommandChanceWinningVoucherDefault() :
            applicationConfiguration.getCommandMoreChanceWinningVoucher();
        
        // Nombre entre 0 et 1, et réduction <= 1
        double randomValue = random.nextDouble();
        if (randomValue <= chanceWinningVoucher) {
            userEdulink.setHasReductionOnNextCommand(true);
        }
        userEdulink.setLastTimeSpinReduction(now);
        entityManager.merge(userEdulink);
        return userEdulink.getHasReductionOnNextCommand();
    }

    @Override
    @Transactional
    public Boolean getHasReductionOnNextCommandByUserId(Long idUser) {
        UserEdulink userEdulink = userService.getUserById(idUser);
        if (userEdulink.getHasReductionOnNextCommand() == null) {
            userEdulink.setHasReductionOnNextCommand(false);
            entityManager.merge(userEdulink);
        }
        return userEdulink.getHasReductionOnNextCommand();
    }
    

    /***
     * Fonction qui applique le pourcentage de réduction au prix, et renvoie la valeur de la réduction
     * ainsi que le nouveau prix avec la réduction appliquée
     * @param user: UserEdulink
     * @param priceWithoutReduction: double
     * @return double[2]
     */
    @Override
    @Transactional
    public double[] checkAndApplyReduction(UserEdulink user, double priceWithoutReduction) {    
        double finalPrice = priceWithoutReduction;
        double valueReduction = 0.0;
        if (user.getHasReductionOnNextCommand() == null) {
            user.setHasReductionOnNextCommand(false);
            entityManager.merge(user);
        }
        if (user.getHasReductionOnNextCommand()) {
            user.setHasReductionOnNextCommand(false);
            valueReduction = priceWithoutReduction * applicationConfiguration.getCommandVoucherPercentageValue();
            if (valueReduction > applicationConfiguration.getCommandMaxReductionValue()) {
                valueReduction = applicationConfiguration.getCommandMaxReductionValue();
            }
            finalPrice = priceWithoutReduction - valueReduction;
            entityManager.merge(user);
        }
        return new double[]{valueReduction, finalPrice};
    }

    /***
     * /!\ Utile pour les tests /!\
     * Fais en sorte de reset la valeur boolean du coupon et la date de spin de la roulette, pour que le user
     * puisse relancer la roulette de réduction
     * @param idUser: Long
     */
    @Override
    @Transactional
    public void resetSpinRouletteReduction(Long idUser) {
        UserEdulink userEdulink = userService.getUserById(idUser);
        userEdulink.setHasReductionOnNextCommand(false);
        userEdulink.setLastTimeSpinReduction(null);
        entityManager.merge(userEdulink);
    }

    @Override
    @Transactional
    public PanierPriceResponse getPanierPrice(List<PanierItem> items, String username) {
        UserEdulink user = userService.getUserByUsername(username);
        PanierPriceResponse panierPriceResponse = new PanierPriceResponse();
        
        double price = 0.0;
        double valueReduction = 0.0;
        for (PanierItem pi : items) {
            price += pi.getQuantite() * pi.getProduit().getPrix();
        }
        panierPriceResponse.setPriceWithoutReduction(price);

        
        if (user.getHasReductionOnNextCommand() == null) {
            user.setHasReductionOnNextCommand(false);
            entityManager.merge(user);
        }
        if (user.getHasReductionOnNextCommand()) {
            valueReduction = price * applicationConfiguration.getCommandVoucherPercentageValue();
            if (valueReduction > applicationConfiguration.getCommandMaxReductionValue()) {
                valueReduction = applicationConfiguration.getCommandMaxReductionValue();
            }
        }

        panierPriceResponse.setValueReduction(valueReduction);
        panierPriceResponse.setPriceWithReduction(price - valueReduction);
        return panierPriceResponse;
    }

    
}
