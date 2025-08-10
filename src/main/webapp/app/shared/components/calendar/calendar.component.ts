import { Component, Input, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { NgbDate, NgbDateStruct, NgbCalendar, NgbDatepickerModule } from '@ng-bootstrap/ng-bootstrap';
import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { faChevronLeft, faChevronRight } from '@fortawesome/free-solid-svg-icons';
import dayjs, { Dayjs } from 'dayjs';
import 'dayjs/locale/fr';

import { CalendarService } from 'app/core/calendar/calendar.service';

@Component({
  selector: 'jhi-calendar',
  standalone: true,
  imports: [CommonModule, FormsModule, NgbDatepickerModule, FontAwesomeModule],
  templateUrl: './calendar.component.html',
  styleUrls: ['./calendar.component.scss']
})
export class CalendarComponent implements OnInit {
  @Input() year: number = dayjs().year();
  @Input() month: number = dayjs().month();
  
  joursFeries: Set<string> = new Set();
  joursOuvrables: Set<number> = new Set();
  loading = true;
  
  // Icônes FontAwesome
  faChevronLeft = faChevronLeft;
  faChevronRight = faChevronRight;
  
  private calendarService = inject(CalendarService);
  
  ngOnInit(): void {
    this.loadCalendarData();
  }
  
  loadCalendarData(): void {
    this.loading = true;
    this.calendarService.getCalendarData(this.year, this.month).subscribe({
      next: ({ joursFeries, joursOuvrables }) => {
        this.joursFeries = joursFeries;
        this.joursOuvrables = joursOuvrables;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }
  
  onDateSelect(event: { next: { year: number, month: number } }): void {
    // L'événement de navigation fournit un objet avec une propriété 'next' qui contient l'année et le mois
    this.year = event.next.year;
    this.month = event.next.month - 1; // Ajustement car les mois commencent à 1 dans NgbDate
    this.loadCalendarData();
  }
  
  getDayClass(date: NgbDate): string {
    const day = dayjs(new Date(date.year, date.month - 1, date.day));
    const dateStr = day.format('YYYY-MM-DD');
    
    const classes = [];
    
    if (this.calendarService.isJourFerie(day, this.joursFeries)) {
      classes.push('ferie');
    } else if (this.calendarService.isWeekend(day)) {
      if (this.calendarService.isJourOuvrable(day, this.joursOuvrables)) {
        classes.push('weekend-ouvrable');
      } else {
        classes.push('weekend');
      }
    } else if (!this.calendarService.isJourOuvrable(day, this.joursOuvrables)) {
      classes.push('non-ouvrable');
    } else {
      classes.push('ouvrable');
    }
    
    return classes.join(' ');
  }
  
  getMonthName(): string {
    return dayjs(new Date(this.year, this.month, 1)).format('MMMM YYYY');
  }
  
  previousMonth(): void {
    if (this.month === 0) {
      this.month = 11;
      this.year--;
    } else {
      this.month--;
    }
    this.loadCalendarData();
  }
  
  nextMonth(): void {
    if (this.month === 11) {
      this.month = 0;
      this.year++;
    } else {
      this.month++;
    }
    this.loadCalendarData();
  }
}
