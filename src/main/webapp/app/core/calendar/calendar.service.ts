import { Injectable, inject } from '@angular/core';
import { Dayjs } from 'dayjs';
import { Observable, forkJoin, map } from 'rxjs';
import { JourFerieService } from 'app/entities/jour-ferie/service/jour-ferie.service';
import { JourOuvrableService } from 'app/entities/jour-ouvrable/service/jour-ouvrable.service';

@Injectable({ providedIn: 'root' })
export class CalendarService {
  private jourFerieService = inject(JourFerieService);
  private jourOuvrableService = inject(JourOuvrableService);

  getCalendarData(year: number, month: number): Observable<{
    joursFeries: Set<string>;
    joursOuvrables: Set<number>; // 0-6 (dimanche-samedi)
  }> {
    return forkJoin([
      this.jourFerieService.query({
        'annee.equals': year.toString(),
        'mois.equals': (month + 1).toString(),
      }).pipe(map(response => response.body || [])),
      this.jourOuvrableService.query({
        'annee.equals': year.toString(),
        'mois.equals': (month + 1).toString(),
      }).pipe(map(response => response.body || []))
    ]).pipe(
      map(([joursFeries, joursOuvrables]) => {
        // Extraire les jours ouvrables et les convertir en nombres
        const joursOuvrablesSet = new Set<number>();
        if (joursOuvrables && joursOuvrables.length > 0) {
          const joursOuvrablesStr = joursOuvrables[0].joursOuvrables;
          if (joursOuvrablesStr) {
            joursOuvrablesStr.split(',').forEach((j: string) => {
              const jour = parseInt(j.trim(), 10);
              if (!isNaN(jour)) {
                joursOuvrablesSet.add(jour);
              }
            });
          }
        }
        
        return {
          joursFeries: new Set(joursFeries
            .filter(jf => jf.date)
            .map(jf => jf.date!.format('YYYY-MM-DD'))
          ),
          joursOuvrables: joursOuvrablesSet
        };
      })
    );
  }

  isWeekend(day: Dayjs): boolean {
    return day.day() === 0 || day.day() === 6;
  }

  isJourFerie(date: Dayjs, joursFeries: Set<string>): boolean {
    return joursFeries.has(date.format('YYYY-MM-DD'));
  }

  isJourOuvrable(day: Dayjs, joursOuvrables: Set<number>): boolean {
    return joursOuvrables.has(day.day());
  }
}
