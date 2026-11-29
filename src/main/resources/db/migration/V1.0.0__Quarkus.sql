create table child (
                       age integer,
                       sex smallint check (sex between 0 and 1),
                       id bigserial not null,
                       school_class_id bigint,
                       first_name varchar(255),
                       last_name varchar(255),
                       primary key (id)
);

create table class_level (
                             id bigserial not null,
                             level_name varchar(255) unique,
                             primary key (id)
);

create table Commande (
                          delivered boolean not null,
                          paid boolean not null,
                          evenement_id bigint,
                          id bigserial not null,
                          user_id bigint,
                          primary key (id)
);

create table CommandeItem (
                              priceAtPurchase float(53),
                              quantite integer not null,
                              child_id bigint,
                              id bigserial not null,
                              order_id bigint,
                              produit_id bigint,
                              primary key (id)
);

create table CreneauReservation (
                                    beginDate timestamp(6) not null,
                                    endDate timestamp(6) not null,
                                    evenement_id bigint not null,
                                    id bigserial not null,
                                    lieu varchar(255) not null,
                                    primary key (id)
);

create table Evenement (
                           beginDate timestamp(6) not null,
                           createdDate timestamp(6),
                           endDate timestamp(6) not null,
                           id bigserial not null,
                           updatedDate timestamp(6),
                           description varchar(255),
                           nom varchar(255) not null,
                           primary key (id)
);

create table evenement_class (
                                 class_id bigint not null,
                                 evenement_id bigint not null,
                                 primary key (class_id, evenement_id)
);

create table PanierItem (
                            quantite integer not null check (quantite>=1),
                            evenement_id bigint,
                            id bigserial not null,
                            produit_id bigint,
                            user_id bigint,
                            primary key (id)
);

create table Produit (
                         is_deleted boolean,
                         prix float(53) not null check (prix>=0),
                         id bigserial not null,
                         nom varchar(30) not null,
                         description varchar(255),
                         image varchar(255),
                         primary key (id)
);

create table school_class (
                              class_level_id bigint,
                              id bigserial not null,
                              teacher_id bigint unique,
                              class_name varchar(255) unique,
                              primary key (id)
);

create table token (
                       id bigserial not null,
                       user_id bigint,
                       value varchar(1000) not null unique,
                       primary key (id)
);

create table user_child (
                            child_id bigint not null,
                            user_id bigint not null,
                            primary key (child_id, user_id)
);

create table user_edulink (
                              postcode integer,
                              id bigserial not null,
                              address varchar(255),
                              city varchar(255),
                              first_name varchar(255),
                              last_name varchar(255),
                              mail varchar(255) not null unique,
                              password varchar(255) not null,
                              phone_number varchar(255),
                              sex varchar(255) check (sex in ('HOMME','FEMME')),
                              username varchar(255) not null unique,
                              roles varchar(255) array,
                              primary key (id)
);

create table Vente (
                       venteSeule boolean not null,
                       debutVente timestamp(6) not null,
                       evenement_id bigint not null unique,
                       finPaiement timestamp(6) not null,
                       finVente timestamp(6) not null,
                       id bigserial not null,
                       primary key (id)
);

create table Vente_Produit (
                               Vente_id bigint not null,
                               produits_id bigint not null,
                               primary key (Vente_id, produits_id)
);

alter table if exists child
    add constraint FKe8w7k7383ap54sj7pibieyny4
    foreign key (school_class_id)
    references school_class;

alter table if exists Commande
    add constraint FKpg5ivi4mjl6r5plxpamg3rnmj
    foreign key (evenement_id)
    references Evenement;

alter table if exists Commande
    add constraint FKnon07h8aysheva7jgtracqy1u
    foreign key (user_id)
    references user_edulink;

alter table if exists CommandeItem
    add constraint FKri0kahd5f8hcpm9fbdeggovsm
    foreign key (child_id)
    references child;

alter table if exists CommandeItem
    add constraint FKe8708fllvwshe5y64tqxi8ugr
    foreign key (produit_id)
    references Produit;

alter table if exists CommandeItem
    add constraint FKw3bjryhyh5x3l1sidjy5mpyv
    foreign key (order_id)
    references Commande;

alter table if exists CreneauReservation
    add constraint FKeomxxavejt2yl8m9jovc8cg3r
    foreign key (evenement_id)
    references Evenement;

alter table if exists evenement_class
    add constraint FK8cfrmihaptrxyb9h8foawc799
    foreign key (class_id)
    references school_class;

alter table if exists evenement_class
    add constraint FKk9dflbsh88bweo3o43m8fjc9x
    foreign key (evenement_id)
    references Evenement;

alter table if exists PanierItem
    add constraint FKnmg0gpefjh42hsguewaxi8rxc
    foreign key (evenement_id)
    references Evenement;

alter table if exists PanierItem
    add constraint FK459cc2hn5qi1kmfbokf6mrhip
    foreign key (produit_id)
    references Produit;

alter table if exists PanierItem
    add constraint FKo9ubb2us35v9f64s7x05up0t7
    foreign key (user_id)
    references user_edulink;

alter table if exists school_class
    add constraint FKjy5b0jbdvr06a2emivimactr0
    foreign key (class_level_id)
    references class_level;

alter table if exists school_class
    add constraint FKdoa5l1f8dh9ngnibt1y2q27xa
    foreign key (teacher_id)
    references user_edulink;

alter table if exists user_child
    add constraint FK2xh8rtu3mxp5hynlyfwvls8qr
    foreign key (child_id)
    references child;

alter table if exists user_child
    add constraint FK2nt4ecs4uqyf1po0ujbft3b47
    foreign key (user_id)
    references user_edulink;

alter table if exists Vente
    add constraint FK5yo8ytuwtf33or6kn6cpofd1r
    foreign key (evenement_id)
    references Evenement;

alter table if exists Vente_Produit
    add constraint FKhln3ykilt6yxf1fito7btutq0
    foreign key (produits_id)
    references Produit;

alter table if exists Vente_Produit
    add constraint FKd1icdibm3okuittok2f2isxje
    foreign key (Vente_id)
    references Vente;

