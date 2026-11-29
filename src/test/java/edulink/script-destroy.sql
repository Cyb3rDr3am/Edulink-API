SET session_replication_role = 'replica';
DELETE FROM school_class;
DELETE FROM class_level;
DELETE FROM user_child;

DELETE FROM panierItem;
DELETE FROM commandeitem;
DELETE FROM commande;
DELETE FROM vente_produit;
DELETE FROM produit;
DELETE FROM user_edulink WHERE username = 'ethan';
DELETE FROM user_edulink WHERE username = 'admin';
DELETE FROM user_edulink WHERE username = 'miles';
DELETE FROM user_edulink WHERE username = 'orga1';
DELETE FROM child;
DELETE FROM user_edulink;
DELETE FROM token;
SET session_replication_role = 'origin';