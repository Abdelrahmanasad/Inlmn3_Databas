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

create table member
(
    id    int auto_increment primary key,
    name  varchar(100) not null,
    email varchar(150) not null unique
);

create table booking
(
    member_id        int not null,
    workout_class_id int not null,
    primary key (member_id, workout_class_id),
    constraint fk_booking_member
        foreign key (member_id) references member (id),
    constraint fk_booking_workout_class
        foreign key (workout_class_id) references workout_class (id)
);

insert into instructor (name, phone)
values ('Kalle Anka', '070-111 11 11'),
       ('Nalle Puh', '070-222 22 22'),
       ('Scooby Doo', '070-333 33 33');

insert into workout_class (name, weekday, start_time, max_spots, instructor_id)
values ('Spinning', 'Monday', '17:30:00', 20, 1),
       ('Yoga', 'Monday', '19:00:00', 15, 2),
       ('Bodypump', 'Wednesday', '18:00:00', 25, 1),
       ('Crossfit', 'Friday', '16:30:00', 12, 2);

insert into member (name, email)
values ('Kajsa Anka', 'kajsa.anka@example.com'),
       ('Nasse', 'nasse@example.com'),
       ('Shaggy Rogers', 'shaggy.rogers@example.com');

insert into booking (member_id, workout_class_id)
values (1, 1),
       (1, 2),
       (1, 3),
       (2, 1),
       (2, 4),
       (3, 2);

select wc.id,
       wc.name as workout_class,
       wc.weekday,
       count(b.member_id) as booking_count
from workout_class wc
         left join booking b on wc.id = b.workout_class_id
group by wc.id, wc.name, wc.weekday
order by wc.id;