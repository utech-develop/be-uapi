package com.unou.bootstrap.config;

import com.unou.application.mapper.SampleResultMapper;
import com.unou.application.port.in.CreateSampleUseCase;
import com.unou.application.port.in.GetSampleUseCase;
import com.unou.application.port.in.ListSamplesUseCase;
import com.unou.application.port.in.UpdateSampleUseCase;
import com.unou.application.port.in.DeleteSampleUseCase;
import com.unou.application.port.out.SampleRepositoryPort;
import com.unou.application.usecase.CreateSampleService;
import com.unou.application.usecase.GetSampleService;
import com.unou.application.usecase.ListSamplesService;
import com.unou.application.usecase.UpdateSampleService;
import com.unou.application.usecase.DeleteSampleService;
import com.unou.application.port.in.GetDestinationBySlugUseCase;
import com.unou.application.port.in.ListDestinationsUseCase;
import com.unou.application.port.out.TravelCatalogPort;
import com.unou.application.usecase.travel.GetDestinationBySlugService;
import com.unou.application.usecase.travel.ListDestinationsService;
import com.unou.application.port.in.ChangeBookingStatusUseCase;
import com.unou.application.port.in.CreateBookingUseCase;
import com.unou.application.port.in.LookupBookingUseCase;
import com.unou.application.port.out.BookingRepositoryPort;
import com.unou.application.usecase.travel.ChangeBookingStatusService;
import com.unou.application.usecase.travel.CreateBookingService;
import com.unou.application.usecase.travel.LookupBookingService;
import com.unou.application.port.in.SearchToursUseCase;
import com.unou.application.port.out.TourCatalogPort;
import com.unou.application.usecase.travel.SearchToursService;
import com.unou.application.port.in.GetGuideArticleUseCase;
import com.unou.application.port.in.ListGuideArticlesUseCase;
import com.unou.application.port.out.GuideArticlePort;
import com.unou.application.usecase.travel.GetGuideArticleService;
import com.unou.application.usecase.travel.ListGuideArticlesService;
import com.unou.application.port.in.MarkAttendanceUseCase;
import com.unou.application.port.out.AttendancePort;
import com.unou.application.usecase.travel.MarkAttendanceService;
import com.unou.application.port.in.CreateEventUseCase;
import com.unou.application.port.out.EventRepositoryPort;
import com.unou.application.usecase.travel.CreateEventService;
import com.unou.application.port.in.ManageToursUseCase;
import com.unou.application.port.out.TourManagementPort;
import com.unou.application.usecase.travel.ManageToursService;
import com.unou.application.port.in.EventOperationsUseCase;
import com.unou.application.port.out.EventOperationsPort;
import com.unou.application.usecase.travel.EventOperationsService;
import com.unou.application.port.in.ManageEventTasksUseCase;
import com.unou.application.port.out.EventTaskPort;
import com.unou.application.usecase.travel.ManageEventTasksService;
import com.unou.application.port.in.SaveTourContentUseCase;
import com.unou.application.port.out.TourContentPort;
import com.unou.application.usecase.travel.SaveTourContentService;
import com.unou.application.port.in.GetTourDetailUseCase;
import com.unou.application.port.out.TourDetailPort;
import com.unou.application.usecase.travel.GetTourDetailService;
import com.unou.application.port.in.ManageEventRemindersUseCase;
import com.unou.application.port.out.EventReminderPort;
import com.unou.application.usecase.travel.ManageEventRemindersService;
import com.unou.application.port.in.ManageGuideArticlesUseCase;
import com.unou.application.port.out.GuideArticleManagementPort;
import com.unou.application.usecase.travel.ManageGuideArticlesService;
import com.unou.application.port.in.ListMyTripsUseCase;
import com.unou.application.usecase.travel.ListMyTripsService;
import com.unou.application.port.in.ListEventsUseCase;
import com.unou.application.usecase.travel.ListEventsService;
import com.unou.application.port.in.GetTravelCompanyProfileUseCase;
import com.unou.application.port.out.TravelCompanyProfilePort;
import com.unou.application.usecase.travel.GetTravelCompanyProfileService;
import com.unou.application.port.in.ListTravelCategoriesUseCase;
import com.unou.application.port.out.TravelCategoryPort;
import com.unou.application.usecase.travel.ListTravelCategoriesService;
import org.mapstruct.factory.Mappers;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Registers use cases as beans. Use cases carry no Spring stereotype, so the
 * application layer stays framework-free; wiring happens only here.
 */
@Configuration
public class UseCaseConfig {

    @Bean
    public SampleResultMapper sampleResultMapper() {
        return Mappers.getMapper(SampleResultMapper.class);
    }

    @Bean
    public CreateSampleUseCase createSampleUseCase(SampleRepositoryPort sampleRepositoryPort,
                                                   SampleResultMapper sampleResultMapper) {
        return new CreateSampleService(sampleRepositoryPort, sampleResultMapper);
    }

    @Bean public GetSampleUseCase getSampleUseCase(SampleRepositoryPort repository, SampleResultMapper mapper) { return new GetSampleService(repository, mapper); }
    @Bean public ListSamplesUseCase listSamplesUseCase(SampleRepositoryPort repository, SampleResultMapper mapper) { return new ListSamplesService(repository, mapper); }
    @Bean public UpdateSampleUseCase updateSampleUseCase(SampleRepositoryPort repository, SampleResultMapper mapper) { return new UpdateSampleService(repository, mapper); }
    @Bean public DeleteSampleUseCase deleteSampleUseCase(SampleRepositoryPort repository) { return new DeleteSampleService(repository); }

    @Bean public ListDestinationsUseCase listDestinationsUseCase(TravelCatalogPort catalog) {
        return new ListDestinationsService(catalog);
    }

    @Bean public GetDestinationBySlugUseCase getDestinationBySlugUseCase(TravelCatalogPort catalog) {
        return new GetDestinationBySlugService(catalog);
    }

    @Bean public CreateBookingUseCase createBookingUseCase(BookingRepositoryPort repository) { return new CreateBookingService(repository); }
    @Bean public LookupBookingUseCase lookupBookingUseCase(BookingRepositoryPort repository) { return new LookupBookingService(repository); }
    @Bean public ChangeBookingStatusUseCase changeBookingStatusUseCase(BookingRepositoryPort repository) { return new ChangeBookingStatusService(repository); }
    @Bean public SearchToursUseCase searchToursUseCase(TourCatalogPort catalog) { return new SearchToursService(catalog); }
    @Bean public ListGuideArticlesUseCase listGuideArticlesUseCase(GuideArticlePort articles) { return new ListGuideArticlesService(articles); }
    @Bean public GetGuideArticleUseCase getGuideArticleUseCase(GuideArticlePort articles) { return new GetGuideArticleService(articles); }
    @Bean public MarkAttendanceUseCase markAttendanceUseCase(AttendancePort attendance) { return new MarkAttendanceService(attendance); }
    @Bean public CreateEventUseCase createEventUseCase(EventRepositoryPort events) { return new CreateEventService(events); }
    @Bean public ManageToursUseCase manageToursUseCase(TourManagementPort tours) { return new ManageToursService(tours); }
    @Bean public EventOperationsUseCase eventOperationsUseCase(EventOperationsPort events) { return new EventOperationsService(events); }
    @Bean public ManageEventTasksUseCase manageEventTasksUseCase(EventTaskPort tasks) { return new ManageEventTasksService(tasks); }
    @Bean public SaveTourContentUseCase saveTourContentUseCase(TourContentPort content) { return new SaveTourContentService(content); }
    @Bean public GetTourDetailUseCase getTourDetailUseCase(TourDetailPort details) { return new GetTourDetailService(details); }
    @Bean public ManageEventRemindersUseCase manageEventRemindersUseCase(EventReminderPort reminders) { return new ManageEventRemindersService(reminders); }
    @Bean public ManageGuideArticlesUseCase manageGuideArticlesUseCase(GuideArticleManagementPort articles) { return new ManageGuideArticlesService(articles); }
    @Bean public ListMyTripsUseCase listMyTripsUseCase(BookingRepositoryPort bookings) { return new ListMyTripsService(bookings); }
    @Bean public ListEventsUseCase listEventsUseCase(EventRepositoryPort events) { return new ListEventsService(events); }
    @Bean public GetTravelCompanyProfileUseCase getTravelCompanyProfileUseCase(TravelCompanyProfilePort companies) { return new GetTravelCompanyProfileService(companies); }
    @Bean public ListTravelCategoriesUseCase listTravelCategoriesUseCase(TravelCategoryPort categories) { return new ListTravelCategoriesService(categories); }
}
