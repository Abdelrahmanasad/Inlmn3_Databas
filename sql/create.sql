drop database if exists gymdb;
create database gymdb;
use gymdb;

create table instructor
(
    id    int auto_increment primary key,
    name  varchar(100) not null,
    phone varchar(30)  not null
);

create table workout_class
(
    id            int auto_increment primary key,
    name          varchar(100) not null,
    weekday       varchar(30)  not null,
    start_time    time         not null,
    max_spots     int          not null check (max_spots > 0),
    instructor_id int          not null,
    constraint fk_workout_instructor
        foreign key (instructor_id) references instructor (id)
);

insert into instructor (name, phone)
VALUES ('Kalle Anka', '070-111 11 11'),
       ('Nalle Puh', '070-222 22 22'),
       ('Scooby Doo', '070-333 33 33');

insert into workout_class (name, weekday, start_time, max_spots, instructor_id)
values ('Spinning', 'Monday', '17:30:00', 20, 1),
       ('Yoga', 'Monday', '19:00:00', 15, 2),
       ('Bodypump', 'Wednesday', '18:00:00', 25, 1),
       ('Crossfit', 'Friday', '16:30:00', 12, 2);

select * from workout_class
where weekday = 'Monday'
order by start_time asc;

select wc.name as pass,
       wc.weekday,
       wc.start_time,
       wc.max_spots,
       i.name as instructor
from workout_class wc
         join instructor i on wc.instructor_id = i.id
order by wc.id;


select i.id,
       i.name as instruktor,
       count(wc.id) as antal_pass
from instructor i
         left join workout_class wc on i.id = wc.instructor_id
group by i.id, i.name;


select i.id, i.name, i.phone
from instructor i
         left join workout_class wc on i.id = wc.instructor_id
where wc.id is null;