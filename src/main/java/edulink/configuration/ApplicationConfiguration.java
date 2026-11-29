package edulink.configuration;

import org.eclipse.microprofile.config.inject.ConfigProperty;

import jakarta.enterprise.context.ApplicationScoped;

import lombok.Data;

@ApplicationScoped
@Data
public class ApplicationConfiguration {
    @ConfigProperty(name = "quarkus.hibernate-orm.database.generation")
    String databaseGeneration;

    @ConfigProperty(name = "link.event.front")
    String linkEventFront;

    @ConfigProperty(name = "quarkus.http.port")
    int port;

    @ConfigProperty(name = "quarkus.http.host")
    String host;

    @ConfigProperty(name = "mail.enable")
    Boolean enableMail;

    @ConfigProperty(name = "intervals-nb-seconds")
    int intervalsNbSeconds;

    @ConfigProperty(name = "nb-days-before-end-date")
    int nbDaysBeforeEndDate;

    
    @ConfigProperty(name = "command-chance-winning-voucher-default")
    double commandChanceWinningVoucherDefault;

    @ConfigProperty(name = "command-more-chance-winning-voucher")
    double commandMoreChanceWinningVoucher;

    @ConfigProperty(name = "command-voucher-percentage-value")
    double commandVoucherPercentageValue;

    @ConfigProperty(name = "command-max-reduction-value")
    double commandMaxReductionValue;

    @ConfigProperty(name = "command-days-intervals-start-spin-roulette")
    double commandDaysIntervalsStartSpinRoulette;
}
