INSERT INTO user_edulink (username, password, first_name, last_name, roles, phone_number, mail, address, city, postcode, sex) 
VALUES ('ethan', 'hunt', 'Ethan', 'Hunt', '{"PRESIDENT", "VISITEUR"}', '123456789', 'liam.mayeux62@gmail.com', '123 Street St', 'Cityville', 12345, 'HOMME');

INSERT INTO user_edulink (username, password, first_name, last_name, roles, phone_number, mail, address, city, postcode, sex) 
VALUES ('admin', 'admin', 'admin', 'admin', '{"PARENT", "VISITEUR", "PRESIDENT", "ADMIN"}', '123456789', 'admin@example.com', '123 Street St', 'Cityville', 12345, 'FEMME');

INSERT INTO user_edulink (username, password, first_name, last_name, roles, phone_number, mail, address, city, postcode, sex) 
VALUES ('miles', 'morales', 'miles', 'morales', '{"PARENT"}', '123456789', 'miles.morales@example.com', '123 Street St', 'Cityville', 12345, 'HOMME');

INSERT INTO user_edulink (username, password, first_name, last_name, roles, phone_number, mail, address, city, postcode, sex) 
VALUES ('orga1', 'orga1', 'orga1', 'orga1', '{"ORGANISATEUR"}', '123456789', 'orga1@example.com', '123 Street St', 'Cityville', 12345, 'FEMME');


INSERT INTO class_level (level_name) VALUES ('CP');
INSERT INTO class_level (level_name) VALUES ('CM2');
INSERT INTO class_level (level_name) VALUES ('CM1');
INSERT INTO class_level (level_name) VALUES ('CE2');
INSERT INTO class_level (level_name) VALUES ('CE1');
