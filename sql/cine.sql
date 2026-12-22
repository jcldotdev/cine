drop database if exists cine;
create database cine;
use cine;

create table Cine (
    id_cine int not null,
    nombre varchar(100) not null,
    ciudad varchar(100) not null,
    pais varchar(100) not null,
    primary key (id_cine)
);

create table Sala (
    id_cine int not null,
    numero_sala int not null,
    aforo int not null,
    tipo_proyeccion varchar(50) not null,
    asientos_minusvalidos int not null default 0,
    primary key (id_cine, numero_sala),
    foreign key (id_cine) references Cine(id_cine),
    check (aforo > 0),
    check (asientos_minusvalidos >= 0)
);

create table Pelicula (
    id_pelicula int not null,
    titulo varchar(150) not null,
    duracion_minutos int not null,
    clasificacion_edad varchar(50) not null,
    primary key (id_pelicula),
    check (duracion_minutos > 0)
);

create table Proyeccion (
    id_proyeccion int not null,
    asientos_libres int not null,
    fecha_hora_proyeccion datetime not null,
    id_pelicula int not null,
    id_cine int not null,
    numero_sala int not null,
    primary key (id_proyeccion),
    foreign key (id_pelicula) references Pelicula(id_pelicula),
    foreign key (id_cine, numero_sala) references Sala(id_cine, numero_sala),
    check (asientos_libres >= 0)
);

create table Entrada (
    id_entrada int auto_increment,
    precio decimal(6,2) not null,
    hora_compra datetime not null,
    es_minusvalido boolean not null default false,
    numero_asiento int not null,
    id_proyeccion int not null,
    primary key (id_entrada),
    foreign key (id_proyeccion) references Proyeccion(id_proyeccion),
    check (precio >= 0),
    check (numero_asiento > 0)
);

create table Actor (
    id_actor int not null,
    nombre varchar(100) not null,
    nacionalidad varchar(100) not null,
    fecha_nacimiento date not null,
    primary key (id_actor)
);

create table Actor_aparece_pelicula (
    id_actor int not null,
    id_pelicula int not null,
    primary key (id_actor, id_pelicula),
    foreign key (id_actor) references Actor(id_actor),
    foreign key (id_pelicula) references Pelicula(id_pelicula)
);