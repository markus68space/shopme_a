# shopme

## Modules
- shopme_core: shared domain model and services
- shopme_shop: public shop (port 8085)
- shopme_admin: admin UI (port 8086)

## Build
First depend module shopme_core

cd shopme_core && mvn clean package install

Second populate table roles users from database shopme

insert into roles ( id , name , description )

values
	( 1 , 'user' , 'user' ),
	( 2 , 'admin' , 'administrator');
	
Third shopme_admin

cd shopme_admin && mvn clean spring-boot:run

## Run
cd shopme_shop && mvn spring-boot:run
cd shopme_admin && mvn spring-boot:run

## Test
mvn test
cd shopme_admin && mvn test
