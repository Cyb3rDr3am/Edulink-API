package edulink.service.implementation;

import io.quarkus.mailer.MailTemplate.MailTemplateInstance;
import io.quarkus.qute.CheckedTemplate;

public class MailTemplates {
    @CheckedTemplate
    public static class Templates {
        /*** Création d'un nouvel événement */
        public static native MailTemplateInstance newEvent(String event_link, String name_event);
        
        /*** Rappel fin événement */
        public static native MailTemplateInstance reminderEndEvent(String event_link, String name_event); 

        /*** Début pour aller payer la commande */
        public static native MailTemplateInstance startPaymentOrder(String name, String name_event, String value); 
        
        /*** Rappel pour aller payer la commande */
        public static native MailTemplateInstance reminderEndPaymentOrder(String name, String id_command, String name_event, String value); 
        
        /*** Aller chercher sa commande */
        public static native MailTemplateInstance orderArriving(String name, String id_command, String name_event, 
            String room, String start_date, String end_date); 

        ///////////////////////////////////////////
        ///////////////////////////////////////////

        /*** Demande de reset du password */
        public static native MailTemplateInstance forgottenPassword(String token, String mail, String reset_password_link); 
        /*** Envoi du password */
        public static native MailTemplateInstance newPassword(String name, String password); 
    }
}
