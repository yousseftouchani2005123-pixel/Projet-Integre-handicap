@echo off
REM =====================================================================
REM Setup automatique de la base de donnees pour le projet
REM Gestion Handicap UIR.
REM
REM Prerequis :
REM   - XAMPP installe avec MySQL demarre
REM   - Java 21 + Maven installes
REM
REM Usage : double-cliquer sur ce fichier OU lancer dans un cmd :
REM   setup.bat
REM =====================================================================

setlocal enabledelayedexpansion

REM Cherche mysql.exe dans XAMPP, sinon dans le PATH
set MYSQL=C:\xampp\mysql\bin\mysql.exe
if not exist "%MYSQL%" set MYSQL=mysql

REM Verifie que MySQL est accessible
"%MYSQL%" -u root -e "SELECT 1;" >nul 2>&1
if errorlevel 1 (
    echo [ERREUR] Impossible de se connecter a MySQL.
    echo Verifie que :
    echo   1. XAMPP MySQL est demarre
    echo   2. Le compte root n'a pas de mot de passe (config XAMPP par defaut)
    echo Sinon edite ce script et ajoute l'option -p ton_mot_de_passe
    pause
    exit /b 1
)

echo ============================================
echo  Setup base de donnees gestion_demandes
echo ============================================
echo.

echo [1/5] Creation de la base + schema initial...
"%MYSQL%" -u root < "%~dp0gestion_demandes.sql"
if errorlevel 1 ( echo [ECHEC] gestion_demandes.sql & pause & exit /b 1 )

echo [2/5] Migration 01 (historique)...
"%MYSQL%" -u root gestion_demandes < "%~dp0migrations\01_add_historique.sql"
if errorlevel 1 ( echo [ECHEC] migration 01 & pause & exit /b 1 )

echo [3/5] Migration 02 (filiere + telephone + priorite reclamation)...
"%MYSQL%" -u root gestion_demandes < "%~dp0migrations\02_add_email_verification.sql"
if errorlevel 1 ( echo [ECHEC] migration 02 & pause & exit /b 1 )

echo [4/5] Migration 03 (date souhaitee + priorite demande)...
"%MYSQL%" -u root gestion_demandes < "%~dp0migrations\03_add_demande_fields.sql"
if errorlevel 1 ( echo [ECHEC] migration 03 & pause & exit /b 1 )

echo [5/5] Migration 04 (compte actif)...
"%MYSQL%" -u root gestion_demandes < "%~dp0migrations\04_add_compte_actif.sql"
if errorlevel 1 ( echo [ECHEC] migration 04 & pause & exit /b 1 )

echo.
echo ============================================
echo  TERMINE. Tu peux maintenant lancer :
echo    mvn javafx:run
echo ============================================
echo.
echo Comptes de demo :
echo   Admin    : admin@univ.ma / admin123
echo   Etudiant : m.alami@etu.univ.ma / pass123
echo.
pause
