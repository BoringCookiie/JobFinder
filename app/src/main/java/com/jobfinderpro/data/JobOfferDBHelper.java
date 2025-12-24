package com.jobfinderpro.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.jobfinderpro.utils.Constants;

/**
 * SQLiteOpenHelper pour la gestion de la base de données JobFinder Pro.
 * Gère la création des tables et le seeding des données initiales.
 */
public class JobOfferDBHelper extends SQLiteOpenHelper {

        // Requête de création de la table users
        private static final String SQL_CREATE_USERS = "CREATE TABLE " + Constants.TABLE_USERS + " (" +
                        Constants.COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        Constants.COLUMN_USER_NAME + " TEXT NOT NULL, " +
                        Constants.COLUMN_USER_EMAIL + " TEXT NOT NULL UNIQUE, " +
                        Constants.COLUMN_USER_PHONE + " TEXT, " +
                        Constants.COLUMN_USER_PASSWORD + " TEXT NOT NULL, " +
                        Constants.COLUMN_USER_ROLE + " TEXT NOT NULL)";

        // Requête de création de la table job_offers
        private static final String SQL_CREATE_JOB_OFFERS = "CREATE TABLE " + Constants.TABLE_JOB_OFFERS + " (" +
                        Constants.COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        Constants.COLUMN_TITLE + " TEXT NOT NULL, " +
                        Constants.COLUMN_DESCRIPTION + " TEXT NOT NULL, " +
                        Constants.COLUMN_COMPANY_NAME + " TEXT NOT NULL, " +
                        Constants.COLUMN_LOCATION + " TEXT NOT NULL, " +
                        Constants.COLUMN_CONTRACT_TYPE + " TEXT NOT NULL, " +
                        Constants.COLUMN_SALARY_RANGE + " TEXT, " +
                        Constants.COLUMN_PUBLICATION_DATE + " TEXT NOT NULL, " +
                        Constants.COLUMN_IMAGE_URL + " TEXT, " +
                        Constants.COLUMN_IS_FAVORITE + " INTEGER DEFAULT 0, " +
                        Constants.COLUMN_RECRUITER_ID + " INTEGER)";

        // Requête de création de la table applications
        private static final String SQL_CREATE_APPLICATIONS = "CREATE TABLE " + Constants.TABLE_APPLICATIONS + " (" +
                        Constants.COLUMN_APP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        Constants.COLUMN_APP_JOB_OFFER_ID + " INTEGER NOT NULL, " +
                        Constants.COLUMN_APP_APPLICANT_ID + " INTEGER NOT NULL, " +
                        Constants.COLUMN_APP_DATE + " TEXT NOT NULL, " +
                        Constants.COLUMN_APP_STATUS + " TEXT DEFAULT 'PENDING')";

        private static final String SQL_DELETE_JOB_OFFERS = "DROP TABLE IF EXISTS " + Constants.TABLE_JOB_OFFERS;
        private static final String SQL_DELETE_USERS = "DROP TABLE IF EXISTS " + Constants.TABLE_USERS;
        private static final String SQL_DELETE_APPLICATIONS = "DROP TABLE IF EXISTS " + Constants.TABLE_APPLICATIONS;

        public JobOfferDBHelper(Context context) {
                super(context, Constants.DATABASE_NAME, null, Constants.DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
                // Créer les tables
                db.execSQL(SQL_CREATE_USERS);
                db.execSQL(SQL_CREATE_JOB_OFFERS);
                db.execSQL(SQL_CREATE_APPLICATIONS);

                // Insérer les données initiales (seeding)
                seedInitialData(db);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
                // En cas de mise à jour, on supprime et recrée
                db.execSQL(SQL_DELETE_APPLICATIONS);
                db.execSQL(SQL_DELETE_JOB_OFFERS);
                db.execSQL(SQL_DELETE_USERS);
                onCreate(db);
        }

        @Override
        public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
                onUpgrade(db, oldVersion, newVersion);
        }

        /**
         * Insertion des données initiales (16 offres d'emploi variées)
         */
        private void seedInitialData(SQLiteDatabase db) {
                // Offre 1 - Développeur Full Stack
                insertJobOffer(db,
                                "Développeur Full Stack Java/Angular",
                                "Nous recherchons un développeur Full Stack passionné pour rejoindre notre équipe innovation. "
                                                +
                                                "Vous travaillerez sur des projets stimulants utilisant Java Spring Boot côté backend et Angular côté frontend. "
                                                +
                                                "Responsabilités : développement de nouvelles fonctionnalités, revue de code, participation aux cérémonies Agile. "
                                                +
                                                "Profil recherché : 3+ ans d'expérience, maîtrise de Java 17+, Spring Boot, Angular 15+, SQL. "
                                                +
                                                "Avantages : télétravail partiel, tickets restaurant, mutuelle premium, RTT.",
                                "TechCorp Solutions",
                                "Paris 8ème",
                                Constants.CONTRACT_CDI,
                                "45 000€ - 55 000€",
                                "2024-12-05",
                                "https://ui-avatars.com/api/?name=TC&background=6366f1&color=fff&size=128");

                // Offre 2 - Designer UX/UI
                insertJobOffer(db,
                                "Designer UX/UI Senior",
                                "DesignHub recherche un Designer UX/UI Senior pour créer des expériences utilisateur exceptionnelles. "
                                                +
                                                "Vous serez responsable de la conception d'interfaces pour nos applications web et mobiles. "
                                                +
                                                "Missions : recherche utilisateur, wireframes, prototypes haute-fidélité, design system. "
                                                +
                                                "Outils : Figma, Adobe Creative Suite, Principle, InVision. " +
                                                "Profil : 5+ ans d'expérience, portfolio solide, sensibilité aux tendances design.",
                                "DesignHub Agency",
                                "Lyon 3ème",
                                Constants.CONTRACT_CDI,
                                "40 000€ - 50 000€",
                                "2024-12-04",
                                "https://ui-avatars.com/api/?name=DH&background=ec4899&color=fff&size=128");

                // Offre 3 - Chef de Projet Digital
                insertJobOffer(db,
                                "Chef de Projet Digital",
                                "InnovateSAS recrute un Chef de Projet Digital pour piloter nos projets de transformation numérique. "
                                                +
                                                "Vous coordonnerez les équipes techniques et métiers pour livrer des projets dans les délais. "
                                                +
                                                "Responsabilités : gestion du planning, budget, risques, communication stakeholders. "
                                                +
                                                "Méthodologies : Agile Scrum, SAFe, Prince2 appréciées. " +
                                                "Profil : 4+ ans en gestion de projet IT, excellentes capacités de communication.",
                                "InnovateSAS",
                                "Bordeaux",
                                Constants.CONTRACT_CDI,
                                "50 000€ - 60 000€",
                                "2024-12-03",
                                "https://ui-avatars.com/api/?name=IS&background=10b981&color=fff&size=128");

                // Offre 4 - Développeur Mobile Android
                insertJobOffer(db,
                                "Développeur Mobile Android Senior",
                                "AppMasters cherche un développeur Android expérimenté pour renforcer son équipe mobile. "
                                                +
                                                "Vous développerez des applications Android natives performantes et maintenables. "
                                                +
                                                "Stack technique : Kotlin/Java, Jetpack Compose, MVVM, Retrofit, Room, Coroutines. "
                                                +
                                                "Atouts : publication sur Play Store, tests unitaires, CI/CD, code review. "
                                                +
                                                "Environnement : startup en croissance, projets variés, formation continue.",
                                "AppMasters Studio",
                                "Toulouse",
                                Constants.CONTRACT_CDI,
                                "42 000€ - 52 000€",
                                "2024-12-02",
                                "https://ui-avatars.com/api/?name=AM&background=f59e0b&color=fff&size=128");

                // Offre 5 - Data Scientist
                insertJobOffer(db,
                                "Data Scientist - Machine Learning",
                                "DataVision recrute un Data Scientist pour développer des modèles de Machine Learning innovants. "
                                                +
                                                "Vous travaillerez sur des projets de prédiction, classification et NLP. "
                                                +
                                                "Technologies : Python, TensorFlow, PyTorch, Scikit-learn, Pandas, SQL. "
                                                +
                                                "Missions : collecte et nettoyage de données, feature engineering, déploiement de modèles. "
                                                +
                                                "Profil : Master/Doctorat en Data Science, statistiques ou domaine connexe.",
                                "DataVision Analytics",
                                "Nantes",
                                Constants.CONTRACT_CDI,
                                "55 000€ - 70 000€",
                                "2024-12-01",
                                "https://ui-avatars.com/api/?name=DV&background=8b5cf6&color=fff&size=128");

                // Offre 6 - Stagiaire Marketing Digital
                insertJobOffer(db,
                                "Stagiaire Marketing Digital (6 mois)",
                                "StartupFlow propose un stage enrichissant en marketing digital au sein d'une startup dynamique. "
                                                +
                                                "Vous participerez à la stratégie d'acquisition et de fidélisation clients. "
                                                +
                                                "Missions : gestion réseaux sociaux, création de contenu, campagnes publicitaires, analytics. "
                                                +
                                                "Outils : Google Ads, Meta Business, Mailchimp, Google Analytics, Canva. "
                                                +
                                                "Profil : étudiant Bac+4/5 en marketing, autonome et créatif.",
                                "StartupFlow",
                                "Paris 11ème",
                                Constants.CONTRACT_STAGE,
                                "800€ - 1 200€/mois",
                                "2024-11-30",
                                "https://ui-avatars.com/api/?name=SF&background=06b6d4&color=fff&size=128");

                // Offre 7 - Consultant SAP
                insertJobOffer(db,
                                "Consultant SAP FI/CO",
                                "ConsultPro recherche un Consultant SAP FI/CO pour accompagner nos clients grands comptes. "
                                                +
                                                "Vous interviendrez sur des projets d'implémentation et de maintenance SAP S/4HANA. "
                                                +
                                                "Modules : FI (Finance), CO (Controlling), intégration avec MM et SD. "
                                                +
                                                "Déplacements : missions chez les clients en région Rhône-Alpes. " +
                                                "Profil : 3+ ans d'expérience SAP, certification S/4HANA appréciée.",
                                "ConsultPro Groupe",
                                "Lyon",
                                Constants.CONTRACT_CDD,
                                "45 000€ - 55 000€",
                                "2024-11-29",
                                "https://ui-avatars.com/api/?name=CP&background=ef4444&color=fff&size=128");

                // Offre 8 - DevOps Engineer
                insertJobOffer(db,
                                "DevOps Engineer / SRE",
                                "CloudTech recrute un DevOps Engineer pour automatiser et fiabiliser nos infrastructures cloud. "
                                                +
                                                "Vous mettrez en place des pipelines CI/CD et veillerez à la haute disponibilité des services. "
                                                +
                                                "Technologies : AWS/GCP, Kubernetes, Docker, Terraform, Ansible, Jenkins/GitLab CI. "
                                                +
                                                "Monitoring : Prometheus, Grafana, ELK Stack. " +
                                                "Profil : 3+ ans en DevOps/SRE, culture SLA et incident management.",
                                "CloudTech Infrastructure",
                                "Lille",
                                Constants.CONTRACT_CDI,
                                "48 000€ - 60 000€",
                                "2024-11-28",
                                "https://ui-avatars.com/api/?name=CT&background=3b82f6&color=fff&size=128");

                // Offre 9 - Product Manager
                insertJobOffer(db,
                                "Product Manager - Fintech",
                                "ProductHouse recherche un Product Manager pour piloter la roadmap de nos produits fintech. "
                                                +
                                                "Vous définirez la vision produit et prioriserez les fonctionnalités avec les équipes. "
                                                +
                                                "Responsabilités : discovery, user stories, coordination dev/design, go-to-market. "
                                                +
                                                "Secteur : paiement en ligne, néobanque, conformité réglementaire. " +
                                                "Profil : 4+ ans en Product Management, connaissance du secteur financier.",
                                "ProductHouse",
                                "Paris La Défense",
                                Constants.CONTRACT_CDI,
                                "55 000€ - 65 000€",
                                "2024-11-27",
                                "https://ui-avatars.com/api/?name=PH&background=14b8a6&color=fff&size=128");

                // Offre 10 - Développeur Python (Télétravail)
                insertJobOffer(db,
                                "Développeur Python Backend - Full Remote",
                                "PyTech propose un poste 100% télétravail pour un développeur Python expérimenté. " +
                                                "Vous développerez des APIs REST et des services backend haute performance. "
                                                +
                                                "Stack : Python 3.11+, FastAPI/Django, PostgreSQL, Redis, RabbitMQ, Docker. "
                                                +
                                                "Méthodologie : Agile Scrum, code review, pair programming à distance. "
                                                +
                                                "Avantages : flexibilité horaire, équipement fourni, team building trimestriel.",
                                "PyTech Remote",
                                "Montpellier (Full Remote)",
                                Constants.CONTRACT_TELETRAVAIL,
                                "40 000€ - 50 000€",
                                "2024-11-26",
                                "https://ui-avatars.com/api/?name=PT&background=eab308&color=fff&size=128");

                // Offre 11 - Chargé(e) RH
                insertJobOffer(db,
                                "Chargé(e) de Ressources Humaines",
                                "HRSolutions recrute un(e) Chargé(e) RH pour accompagner la croissance de nos clients. "
                                                +
                                                "Vous gérerez l'ensemble du cycle RH : recrutement, intégration, formation, paie. "
                                                +
                                                "Missions : entretiens, contrats de travail, gestion des absences, relations sociales. "
                                                +
                                                "Outils : SIRH, ATS (Workable, Lever), Suite Office. " +
                                                "Profil : Bac+3/5 en RH, 2+ ans d'expérience, sens de la confidentialité.",
                                "HRSolutions Conseil",
                                "Marseille",
                                Constants.CONTRACT_CDI,
                                "35 000€ - 42 000€",
                                "2024-11-25",
                                "https://ui-avatars.com/api/?name=HR&background=a855f7&color=fff&size=128");

                // Offre 12 - Architecte Cloud
                insertJobOffer(db,
                                "Architecte Cloud AWS/Azure",
                                "CloudArch recherche un Architecte Cloud Senior pour concevoir des infrastructures scalables. "
                                                +
                                                "Vous définirez l'architecture technique et accompagnerez les équipes dans l'adoption du cloud. "
                                                +
                                                "Expertise : AWS (Solutions Architect Pro) ou Azure (Solutions Architect Expert). "
                                                +
                                                "Compétences : microservices, serverless, sécurité cloud, FinOps. " +
                                                "Leadership : mentoring des équipes, veille technologique, documentation.",
                                "CloudArch Solutions",
                                "Nice",
                                Constants.CONTRACT_CDI,
                                "65 000€ - 80 000€",
                                "2024-11-24",
                                "https://ui-avatars.com/api/?name=CA&background=0ea5e9&color=fff&size=128");

                // Offre 13 - Stagiaire Développeur Web
                insertJobOffer(db,
                                "Stagiaire Développeur Web Frontend",
                                "WebAgency offre un stage de 6 mois pour un étudiant passionné par le développement web. "
                                                +
                                                "Vous participerez à la création de sites web modernes et responsives. "
                                                +
                                                "Technologies : HTML5, CSS3, JavaScript, React ou Vue.js, Git. " +
                                                "Encadrement : mentor dédié, formation continue, projets réels. " +
                                                "Profil : étudiant Bac+3/5 en informatique, portfolio apprécié.",
                                "WebAgency Digital",
                                "Strasbourg",
                                Constants.CONTRACT_STAGE,
                                "600€ - 1 000€/mois",
                                "2024-11-23",
                                "https://ui-avatars.com/api/?name=WA&background=f97316&color=fff&size=128");

                // Offre 14 - Responsable Commercial
                insertJobOffer(db,
                                "Responsable Commercial B2B",
                                "SalesForce Solutions recrute un Responsable Commercial pour développer notre portefeuille clients. "
                                                +
                                                "Vous prospecterez de nouveaux comptes et fidéliserez les clients existants. "
                                                +
                                                "Secteur : solutions SaaS pour entreprises, cycle de vente 3-6 mois. " +
                                                "Objectifs : développement CA de 30%, 50+ rendez-vous/mois. " +
                                                "Package : fixe + variable déplafonné, véhicule de fonction, téléphone.",
                                "SalesForce Solutions",
                                "Rennes",
                                Constants.CONTRACT_CDD,
                                "40 000€ - 50 000€ + variable",
                                "2024-11-22",
                                "https://ui-avatars.com/api/?name=SS&background=84cc16&color=fff&size=128");

                // Offre 15 - Ingénieur QA (Télétravail)
                insertJobOffer(db,
                                "Ingénieur QA Automation - Remote",
                                "QualityFirst propose un poste d'Ingénieur QA en télétravail complet. " +
                                                "Vous automatiserez les tests et garantirez la qualité de nos applications. "
                                                +
                                                "Outils : Selenium, Cypress, Playwright, JUnit, TestNG, Jenkins. " +
                                                "Méthodologie : BDD (Cucumber), tests API (Postman, RestAssured). " +
                                                "Profil : 3+ ans en QA automation, rigueur et sens du détail.",
                                "QualityFirst Tech",
                                "Grenoble (Full Remote)",
                                Constants.CONTRACT_TELETRAVAIL,
                                "38 000€ - 48 000€",
                                "2024-11-21",
                                "https://ui-avatars.com/api/?name=QF&background=d946ef&color=fff&size=128");

                // Offre 16 - Lead Developer
                insertJobOffer(db,
                                "Lead Developer Java/Kotlin",
                                "TechLead Corp recherche un Lead Developer pour encadrer une équipe de 5 développeurs. "
                                                +
                                                "Vous combinerez développement technique (40%) et management d'équipe (60%). "
                                                +
                                                "Stack : Java 21, Kotlin, Spring Boot 3, PostgreSQL, Kafka, Kubernetes. "
                                                +
                                                "Leadership : recrutement, montée en compétences, architecture technique. "
                                                +
                                                "Profil : 6+ ans de développement, expérience de lead, excellent communicant.",
                                "TechLead Corporation",
                                "Bordeaux",
                                Constants.CONTRACT_CDI,
                                "60 000€ - 75 000€",
                                "2024-11-20",
                                "https://ui-avatars.com/api/?name=TL&background=7c3aed&color=fff&size=128");
        }

        /**
         * Méthode helper pour insérer une offre d'emploi
         */
        private void insertJobOffer(SQLiteDatabase db, String title, String description,
                        String companyName, String location, String contractType,
                        String salaryRange, String publicationDate, String imageUrl) {
                ContentValues values = new ContentValues();
                values.put(Constants.COLUMN_TITLE, title);
                values.put(Constants.COLUMN_DESCRIPTION, description);
                values.put(Constants.COLUMN_COMPANY_NAME, companyName);
                values.put(Constants.COLUMN_LOCATION, location);
                values.put(Constants.COLUMN_CONTRACT_TYPE, contractType);
                values.put(Constants.COLUMN_SALARY_RANGE, salaryRange);
                values.put(Constants.COLUMN_PUBLICATION_DATE, publicationDate);
                values.put(Constants.COLUMN_IMAGE_URL, imageUrl);
                values.put(Constants.COLUMN_IS_FAVORITE, 0);
                // Pour les données initiales, on met 0 pour recruiter_id car ce sont des offres
                // du système
                values.put(Constants.COLUMN_RECRUITER_ID, 0);

                db.insert(Constants.TABLE_JOB_OFFERS, null, values);
        }
}
