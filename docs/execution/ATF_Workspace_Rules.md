# Regulile spațiului de lucru ATF J2

## Pe scurt

J2 răspunde de codul consumator pentru mesagerie și SQL. J0 întreține mecanismele publicate ale platformei. Comparați practicile din J1 și J8 acolo unde sunt relevante, păstrând configurația explicită a J2.

- Consultați [protocolul de sincronizare](ATF_Workspace_Synchronization.md) și [procesul de compilare](ATF_Build_And_Execution_Safety.md) înainte de livrare.
- Compilați și testați într-un checkout Git temporar nou, dedicat acestei lucrări, în TMP. Păstrați acolo rezultatele generate, cache-ul Maven și fișele de execuție.
- Comparați hash-urile sursei înainte de promovare și după recitire. Reconciliați editările concurente și promovați selectiv fișierele verificate.
- Păstrați procesele existente și resursele care aparțin altor lucrări. Activitățile LIVE cer profilul explicit de laborator și verificarea dreptului de a opera resursele.
- Păstrați perechile JAR/POM publicate și proveniența curentă în lib. Configurația se păstrează în config.
- Întrețineți README-urile pachetelor și modulelor ca descrieri ale contractelor curente. Dovezile originale ale execuțiilor se păstrează în TMP și în evidența de proveniență.
- Păstrați sursele și regresiile native ale bibliotecilor comune în J0. Politica de consum, adaptoarele și acceptarea nativă rămân în J2.
- Comparațiile de componentă și E2E folosesc formatul standard de audit cu secțiuni pliabile. Testele unitare urmează propriile cerințe de raportare.

Regulile proiectului se păstrează aici și sunt accesibile din [indexul documentației](../README.md). Această locație înlocuiește fișierul AGENTS.md de la rădăcină.
