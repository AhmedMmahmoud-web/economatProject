import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { Router, RouterModule } from '@angular/router';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';
import { NgbDatepickerModule, NgbDateParserFormatter } from '@ng-bootstrap/ng-bootstrap';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { faUsers, faBox, faFileInvoice, faCalendarAlt, faLayerGroup, faUserGroup, faUsersRectangle } from '@fortawesome/free-solid-svg-icons';
import { EmployeeService } from 'app/entities/employee/service/employee.service';
import { GroupeEmployeService } from 'app/entities/groupe-employe/service/groupe-employe.service';
import { PopulationService } from 'app/entities/population/service/population.service';
import { CommandeService } from 'app/entities/commande/service/commande.service';
import { ProduitService } from 'app/entities/produit/service/produit.service';

import SharedModule from 'app/shared/shared.module';
import { AccountService } from 'app/core/auth/account.service';
import { Account } from 'app/core/auth/account.model';
import { CalendarComponent } from 'app/shared/components/calendar/calendar.component';

@Component({
  selector: 'jhi-home',
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss',
  imports: [
    SharedModule, 
    RouterModule, 
    CalendarComponent,
    NgbDatepickerModule,
    FontAwesomeModule
  ],
})
export default class HomeComponent implements OnInit, OnDestroy {
  account = signal<Account | null>(null);
  stats = signal<{
    totalEmployees: number;
    totalGroupes: number;
    totalPopulations: number;
    totalCommandes: number;
    totalProduits: number;
  } | null>(null);

  // Icônes
  faUsers = faUsers;
  faUserGroup = faUserGroup;
  faUsersRectangle = faUsersRectangle;
  faFileInvoice = faFileInvoice;
  faBox = faBox;

  private readonly destroy$ = new Subject<void>();

  private readonly accountService = inject(AccountService);
  private readonly router = inject(Router);
  private readonly employeeService = inject(EmployeeService);
  private readonly groupeEmployeService = inject(GroupeEmployeService);
  private readonly populationService = inject(PopulationService);
  private readonly commandeService = inject(CommandeService);
  private readonly produitService = inject(ProduitService);

  ngOnInit(): void {
    this.accountService
      .getAuthenticationState()
      .pipe(takeUntil(this.destroy$))
      .subscribe(account => {
        this.account.set(account);
        if (account) {
          this.loadStatistics();
        }
      });
  }

  private loadStatistics(): void {
    // Charger les statistiques en parallèle
    Promise.all([
      this.employeeService.query().toPromise(),
      this.groupeEmployeService.query().toPromise(),
      this.populationService.query().toPromise(),
      this.commandeService.query().toPromise(),
      this.produitService.query().toPromise()
    ]).then(([employeesRes, groupesRes, populationsRes, commandesRes, produitsRes]) => {
      this.stats.set({
        totalEmployees: employeesRes?.body?.length || 0,
        totalGroupes: groupesRes?.body?.length || 0,
        totalPopulations: populationsRes?.body?.length || 0,
        totalCommandes: commandesRes?.body?.length || 0,
        totalProduits: produitsRes?.body?.length || 0
      });
    }).catch(error => {
      console.error('Erreur lors du chargement des statistiques:', error);
    });
  }

  login(): void {
    this.router.navigate(['/login']);
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }
}
