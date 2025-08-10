import { TestBed } from '@angular/core/testing';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IJourOuvrable } from '../jour-ouvrable.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../jour-ouvrable.test-samples';

import { JourOuvrableService, RestJourOuvrable } from './jour-ouvrable.service';

const requireRestSample: RestJourOuvrable = {
  ...sampleWithRequiredData,
  date: sampleWithRequiredData.date?.format(DATE_FORMAT),
};

describe('JourOuvrable Service', () => {
  let service: JourOuvrableService;
  let httpMock: HttpTestingController;
  let expectedResult: IJourOuvrable | IJourOuvrable[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(JourOuvrableService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a JourOuvrable', () => {
      const jourOuvrable = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(jourOuvrable).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a JourOuvrable', () => {
      const jourOuvrable = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(jourOuvrable).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a JourOuvrable', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of JourOuvrable', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a JourOuvrable', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    it('should handle exceptions for searching a JourOuvrable', () => {
      const queryObject: any = {
        page: 0,
        size: 20,
        query: '',
        sort: [],
      };
      service.search(queryObject).subscribe(() => expectedResult);

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(null, { status: 500, statusText: 'Internal Server Error' });
      expect(expectedResult).toBe(null);
    });

    describe('addJourOuvrableToCollectionIfMissing', () => {
      it('should add a JourOuvrable to an empty array', () => {
        const jourOuvrable: IJourOuvrable = sampleWithRequiredData;
        expectedResult = service.addJourOuvrableToCollectionIfMissing([], jourOuvrable);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(jourOuvrable);
      });

      it('should not add a JourOuvrable to an array that contains it', () => {
        const jourOuvrable: IJourOuvrable = sampleWithRequiredData;
        const jourOuvrableCollection: IJourOuvrable[] = [
          {
            ...jourOuvrable,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addJourOuvrableToCollectionIfMissing(jourOuvrableCollection, jourOuvrable);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a JourOuvrable to an array that doesn't contain it", () => {
        const jourOuvrable: IJourOuvrable = sampleWithRequiredData;
        const jourOuvrableCollection: IJourOuvrable[] = [sampleWithPartialData];
        expectedResult = service.addJourOuvrableToCollectionIfMissing(jourOuvrableCollection, jourOuvrable);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(jourOuvrable);
      });

      it('should add only unique JourOuvrable to an array', () => {
        const jourOuvrableArray: IJourOuvrable[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const jourOuvrableCollection: IJourOuvrable[] = [sampleWithRequiredData];
        expectedResult = service.addJourOuvrableToCollectionIfMissing(jourOuvrableCollection, ...jourOuvrableArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const jourOuvrable: IJourOuvrable = sampleWithRequiredData;
        const jourOuvrable2: IJourOuvrable = sampleWithPartialData;
        expectedResult = service.addJourOuvrableToCollectionIfMissing([], jourOuvrable, jourOuvrable2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(jourOuvrable);
        expect(expectedResult).toContain(jourOuvrable2);
      });

      it('should accept null and undefined values', () => {
        const jourOuvrable: IJourOuvrable = sampleWithRequiredData;
        expectedResult = service.addJourOuvrableToCollectionIfMissing([], null, jourOuvrable, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(jourOuvrable);
      });

      it('should return initial array if no JourOuvrable is added', () => {
        const jourOuvrableCollection: IJourOuvrable[] = [sampleWithRequiredData];
        expectedResult = service.addJourOuvrableToCollectionIfMissing(jourOuvrableCollection, undefined, null);
        expect(expectedResult).toEqual(jourOuvrableCollection);
      });
    });

    describe('compareJourOuvrable', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareJourOuvrable(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 27359 };
        const entity2 = null;

        const compareResult1 = service.compareJourOuvrable(entity1, entity2);
        const compareResult2 = service.compareJourOuvrable(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 27359 };
        const entity2 = { id: 18658 };

        const compareResult1 = service.compareJourOuvrable(entity1, entity2);
        const compareResult2 = service.compareJourOuvrable(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 27359 };
        const entity2 = { id: 27359 };

        const compareResult1 = service.compareJourOuvrable(entity1, entity2);
        const compareResult2 = service.compareJourOuvrable(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
