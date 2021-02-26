/*
package com.alivecor.service.data.service;

import com.alivecor.service.data.db.repo.PatientConnectionRepo;
import com.alivecor.service.data.db.repo.PatientProfileRepo;
import com.alivecor.service.remoteclient.PostClient;
import org.springframework.beans.factory.annotation.Autowired;

public class PatientProfileService {

    @Autowired
     private PatientProfileRepo patientProfileRepo;

     @Autowired
     private PostClient postClient;

     @Autowired
     private PatientConnectionRepo patientConnectionRepo;

     public void updatePatient(String mrn,PatientProfile patient,String topUp) {

        PatientProfile patientProfile = patientProfileRepo.findByMrn(mrn);
        if(patientProfile!=null)
        {
            postClient.createKardiaPatient(patient.getMrn(),patient.getPhone(),patient.getEmail());
            patientProfile.setMrn(patient.getMrn());
            patientProfile.setPhone(patient.getPhone());
            patientProfile.setEmail(patientProfile.getEmail());
            patientProfile.setIs_sms(patient.getIs_sms());
            patientProfile.setIs_email(patient.getIs_email());
            patientProfileRepo.save(patientProfile);

            String patientProfileId = patientProfile.getId();
          //  String status = active;
           // PatientConnection patientConnection = patientConnectionRepo.findByPatientProfileIdAndStatus(patientProfileId);

          */
/* Long patientConnectionId = patientConnection.getId();
           PatientTopUpHistory patientTopUpHistory = patientTopHistoryRepo.findByPatientConnectionId(patientConnectionId);
           patientTopUpHistory.setEcgTopUp(topUp);*//*


        }
    }
}
*/
